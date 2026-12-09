package br.com.redesurftank.havalshisuku.managers;

import android.content.Context;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.util.Log;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.NetworkInterface;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;

/**
 * "Enviar ao celular": the way Haval Home 3D sends its camera recordings (RecordingShareLink
 * there). A phone on the same Wi-Fi as the head unit, its own hotspot or the network it joined,
 * scans a QR code and gets a page with one download link per saved clip.
 *
 * <p>GET and HEAD only, behind a random token, on the Wi-Fi interfaces only. Only the clips of
 * this share are reachable. Downloads resume (a single Range), a few run at once, and the server
 * stops after {@link #LIFETIME_MS} or on {@link #stop()}; a download already running finishes.
 * The dashcam's own Wi-Fi gets no link: a phone is not on it.
 */
public final class DashcamShareServer {
    private static final String TAG = "DashcamShare";
    public static final long LIFETIME_MS = 60L * 60 * 1000;
    private static final int READ_TIMEOUT_MS = 15_000;
    private static final int MAX_CONNECTIONS = 4;
    private static final int MAX_HEADERS = 64;
    private static final Pattern WIFI_IFACE = Pattern.compile("(wlan|swlan|softap|ap)\\d*");
    private static final char[] TOKEN_CHARS = "abcdefghijkmnpqrstuvwxyz23456789".toCharArray();

    private static ServerSocket server;

    private DashcamShareServer() {}

    /** Where a phone reaches the page: a label for the driver and the URL in the code. */
    public static final class Link {
        public final String label;
        public final String url;

        Link(String label, String url) {
            this.label = label;
            this.url = url;
        }
    }

    public static final class Share {
        public final List<Link> links;
        public final long expiresAtMs;
        public final int count;
        public final long bytes;
        public final String error;

        Share(List<Link> links, long expiresAtMs, int count, long bytes, String error) {
            this.links = links;
            this.expiresAtMs = expiresAtMs;
            this.count = count;
            this.bytes = bytes;
            this.error = error;
        }

        static Share error(String reason) {
            return new Share(Collections.emptyList(), 0, 0, 0, reason);
        }
    }

    /** Starts sharing {@code clips} (stopping any previous share). Call off the main thread. */
    public static synchronized Share start(Context context, List<File> clips) {
        stop();
        Map<String, File> files = new LinkedHashMap<>();
        long bytes = 0;
        if (clips != null) {
            for (File f : clips) {
                if (f != null && f.isFile() && DashcamClipStore.isClipName(f.getName())) {
                    files.put(f.getName(), f);
                    bytes += f.length();
                }
            }
        }
        if (files.isEmpty()) return Share.error("invalid_file");
        List<InetAddress> all = wifiAddresses();
        if (all.isEmpty()) return Share.error("wifi_unavailable");
        int clientIp = clientIp(context);
        List<InetAddress> addrs = new ArrayList<>();
        for (InetAddress a : all) {
            boolean joined = clientIp != 0 && ipv4(a) == clientIp;
            if (!(joined && onCameraNetwork(a, context))) addrs.add(a);
        }
        if (addrs.isEmpty()) return Share.error("on_camera_wifi");
        try {
            String token = newToken(new SecureRandom());
            ServerSocket s = new ServerSocket();
            s.setReuseAddress(true);
            s.bind(new InetSocketAddress(0));
            s.setSoTimeout(1_000);
            List<Link> links = new ArrayList<>();
            for (InetAddress a : addrs) {
                boolean joined = clientIp != 0 && ipv4(a) == clientIp;
                links.add(new Link(joined ? "Outra rede Wi-Fi" : "Wi-Fi do carro",
                        "http://" + a.getHostAddress() + ":" + s.getLocalPort() + "/" + token + "/"));
            }
            // The car's own hotspot first: a phone in the car is most likely on it.
            Collections.sort(links, (x, y) -> Boolean.compare(!x.label.startsWith("Wi-Fi"), !y.label.startsWith("Wi-Fi")));
            long until = System.currentTimeMillis() + LIFETIME_MS;
            server = s;
            Thread t = new Thread(() -> serve(s, files, token, addrs, until), "DashcamShare");
            t.setDaemon(true);
            t.setPriority(Thread.MIN_PRIORITY);
            t.start();
            Log.i(TAG, "share link on port " + s.getLocalPort() + " for " + files.size() + " clips");
            return new Share(links, until, files.size(), bytes, null);
        } catch (Exception e) {
            return Share.error("server_" + e.getClass().getSimpleName());
        }
    }

    public static synchronized void stop() {
        if (server != null) {
            try {
                server.close();
            } catch (IOException ignored) {
                // already closed
            }
        }
        server = null;
    }

    private static void serve(ServerSocket s, Map<String, File> files, String token, List<InetAddress> allowed, long until) {
        AtomicInteger active = new AtomicInteger();
        try {
            while (!s.isClosed() && System.currentTimeMillis() < until) {
                Socket client;
                try {
                    client = s.accept();
                } catch (SocketTimeoutException e) {
                    continue;
                } catch (IOException e) {
                    break; // stop() closed the socket.
                }
                // Only a peer on a Wi-Fi network offered in the links; never the car's internal VLANs.
                if (!allowed.contains(client.getLocalAddress()) || active.get() >= MAX_CONNECTIONS) {
                    try {
                        client.close();
                    } catch (IOException ignored) {
                        // nothing to do
                    }
                    continue;
                }
                active.incrementAndGet();
                Thread worker = new Thread(() -> {
                    try (Socket conn = client) {
                        conn.setSoTimeout(READ_TIMEOUT_MS);
                        answer(conn, files, token);
                    } catch (IOException e) {
                        Log.i(TAG, "connection ended: " + e.getClass().getSimpleName());
                    } finally {
                        active.decrementAndGet();
                    }
                }, "DashcamShareConn");
                worker.setDaemon(true);
                worker.setPriority(Thread.MIN_PRIORITY);
                worker.start();
            }
        } finally {
            try {
                s.close();
            } catch (IOException ignored) {
                // already closed
            }
            synchronized (DashcamShareServer.class) {
                if (server == s) server = null;
            }
            Log.i(TAG, "share stopped");
        }
    }

    /** "" for the page, a clip's name, or null (404). Only this share's clips are reachable. */
    static String route(String target, String token, Map<String, File> files) {
        if (target == null || token == null || token.isEmpty()) return null;
        int q = target.indexOf('?');
        String path = q >= 0 ? target.substring(0, q) : target;
        String prefix = "/" + token + "/";
        if (!path.startsWith(prefix)) return null;
        String rest = path.substring(prefix.length());
        if (rest.isEmpty()) return "";
        return DashcamClipStore.isClipName(rest) && files.containsKey(rest) ? rest : null;
    }

    /** A single "bytes=a-b" / "bytes=a-" / "bytes=-n" range as {start, end}; null for none or one we do not serve. */
    static long[] range(String header, long length) {
        if (header == null || length <= 0) return null;
        String h = header.trim().toLowerCase(Locale.ROOT);
        if (!h.startsWith("bytes=") || h.contains(",")) return null;
        String spec = h.substring(6).trim();
        int dash = spec.indexOf('-');
        if (dash < 0) return null;
        try {
            String a = spec.substring(0, dash).trim();
            String b = spec.substring(dash + 1).trim();
            long start;
            long end;
            if (a.isEmpty()) {
                long n = Long.parseLong(b);
                if (n <= 0) return new long[]{-1, -1};
                start = Math.max(0, length - n);
                end = length - 1;
            } else {
                start = Long.parseLong(a);
                end = b.isEmpty() ? length - 1 : Math.min(Long.parseLong(b), length - 1);
            }
            if (start >= length || start > end) return new long[]{-1, -1};
            return new long[]{start, end};
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static void answer(Socket conn, Map<String, File> files, String token) throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.ISO_8859_1));
        String line = in.readLine();
        String rangeHeader = null;
        int headers = 0;
        for (String h; (h = in.readLine()) != null && !h.isEmpty() && headers++ < MAX_HEADERS; ) {
            int colon = h.indexOf(':');
            if (colon > 0 && h.substring(0, colon).trim().equalsIgnoreCase("Range")) rangeHeader = h.substring(colon + 1);
        }
        OutputStream out = conn.getOutputStream();
        String[] parts = line == null ? new String[0] : line.split(" ");
        boolean head = parts.length >= 2 && "HEAD".equals(parts[0]);
        boolean get = parts.length >= 2 && "GET".equals(parts[0]);
        String name = get || head ? route(parts[1], token, files) : null;
        if (name == null) {
            notFound(out);
        } else if (name.isEmpty()) {
            byte[] page = page(files).getBytes(StandardCharsets.UTF_8);
            header(out, "200 OK", "text/html; charset=utf-8", page.length, null, null);
            if (!head) out.write(page);
        } else {
            File f = files.get(name);
            if (f == null || !f.isFile()) {
                notFound(out);
            } else {
                long length = f.length();
                long[] r = range(rangeHeader, length);
                if (r != null && r[0] < 0) {
                    header(out, "416 Range Not Satisfiable", "text/plain; charset=utf-8", 0, null,
                            "Content-Range: bytes */" + length);
                } else {
                    long start = r == null ? 0 : r[0];
                    long end = r == null ? length - 1 : r[1];
                    header(out, r == null ? "200 OK" : "206 Partial Content", contentType(name), end - start + 1, name,
                            r == null ? null : "Content-Range: bytes " + start + "-" + end + "/" + length);
                    if (!head) copy(f, start, end - start + 1, out);
                }
            }
        }
        out.flush();
    }

    static String contentType(String name) {
        String lower = name.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".ts")) return "video/mp2t";
        if (lower.endsWith(".mov")) return "video/quicktime";
        return "video/mp4";
    }

    private static void copy(File f, long start, long count, OutputStream out) throws IOException {
        byte[] buf = new byte[64 * 1024];
        try (RandomAccessFile raf = new RandomAccessFile(f, "r")) {
            raf.seek(start);
            long left = count;
            while (left > 0) {
                int n = raf.read(buf, 0, (int) Math.min(buf.length, left));
                if (n <= 0) break;
                out.write(buf, 0, n);
                left -= n;
            }
        }
    }

    private static void notFound(OutputStream out) throws IOException {
        header(out, "404 Not Found", "text/plain; charset=utf-8", 9, null, null);
        out.write("Not found".getBytes(StandardCharsets.US_ASCII));
    }

    private static void header(OutputStream out, String status, String type, long length, String attachment, String extra)
            throws IOException {
        StringBuilder b = new StringBuilder("HTTP/1.1 ").append(status).append("\r\n")
                .append("Content-Type: ").append(type).append("\r\n")
                .append("Content-Length: ").append(length).append("\r\n")
                .append("Accept-Ranges: bytes\r\n")
                .append("Cache-Control: no-store\r\nConnection: close\r\n");
        if (attachment != null) b.append("Content-Disposition: attachment; filename=\"").append(attachment).append("\"\r\n");
        if (extra != null) b.append(extra).append("\r\n");
        out.write(b.append("\r\n").toString().getBytes(StandardCharsets.US_ASCII));
    }

    /** The page the code opens: one link per clip. Relative links, so any address works. */
    static String page(Map<String, File> files) {
        StringBuilder rows = new StringBuilder();
        long total = 0;
        for (Map.Entry<String, File> e : files.entrySet()) {
            String name = e.getKey();
            long size = e.getValue().length();
            total += size;
            rows.append("<a href=\"").append(name).append("\" download>").append(name)
                    .append("<small>").append(mb(size)).append("</small></a>");
        }
        return "<!doctype html><html lang=\"pt-BR\"><head><meta charset=\"utf-8\">"
                + "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">"
                + "<title>Vídeos da dashcam</title><style>body{font:17px -apple-system,system-ui,sans-serif;margin:24px;"
                + "color:#111}a{display:block;margin:10px 0;padding:14px 16px;border-radius:12px;background:#0b6e79;"
                + "color:#fff;text-decoration:none;font-weight:600}small{display:block;font-weight:400;opacity:.85}"
                + "p{color:#444}</style></head><body><h1>Vídeos da dashcam</h1>"
                + "<p>" + files.size() + (files.size() == 1 ? " vídeo" : " vídeos") + " · " + mb(total) + " no total.</p>" + rows
                + "<p>O link funciona por 1 hora e só na rede Wi-Fi da central. Se um download parar, toque de novo"
                + " que ele continua de onde parou.</p></body></html>";
    }

    private static String mb(long bytes) {
        return String.format(Locale.ROOT, "%.1f MB", bytes / 1048576.0).replace('.', ',');
    }

    static String newToken(java.util.Random random) {
        char[] out = new char[26];
        for (int i = 0; i < out.length; i++) out[i] = TOKEN_CHARS[random.nextInt(TOKEN_CHARS.length)];
        return new String(out);
    }

    /** Interfaces a phone can share with the unit: its hotspot and the network it joined. Never eth/vlan/tun. */
    static boolean isWifiInterface(String name) {
        return name != null && WIFI_IFACE.matcher(name).matches();
    }

    /** IPv4 addresses of the Wi-Fi interfaces that are up: the unit's hotspot and the network it joined. */
    static List<InetAddress> wifiAddresses() {
        List<InetAddress> out = new ArrayList<>();
        try {
            for (NetworkInterface ni : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!ni.isUp() || ni.isLoopback() || !isWifiInterface(ni.getName())) continue;
                for (InetAddress a : Collections.list(ni.getInetAddresses())) {
                    if (a instanceof Inet4Address && a.isSiteLocalAddress()) out.add(a);
                }
            }
        } catch (IOException | RuntimeException e) {
            Log.w(TAG, "no interfaces", e);
        }
        return out;
    }

    /** The address on the network the unit joined as a client (0 when none), to tell it from the hotspot. */
    @SuppressWarnings("deprecation")
    static int clientIp(Context c) {
        try {
            WifiManager wm = (WifiManager) c.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
            WifiInfo info = wm == null ? null : wm.getConnectionInfo();
            return info == null ? 0 : info.getIpAddress();
        } catch (RuntimeException e) {
            return 0;
        }
    }

    /** WifiInfo's little-endian int for an IPv4 address. */
    static int ipv4(InetAddress a) {
        byte[] b = a.getAddress();
        return (b[0] & 0xff) | (b[1] & 0xff) << 8 | (b[2] & 0xff) << 16 | (b[3] & 0xff) << 24;
    }

    /**
     * The joined network is the dashcam's own Wi-Fi. The HiSilicon camera network is 192.168.0.x
     * like many home routers; treat it as the camera only when the camera answers there.
     */
    private static boolean onCameraNetwork(InetAddress address, Context context) {
        if (DashcamProfile.isNovatekSubnet(address)) return true;
        byte[] b = address.getAddress();
        if ((b[0] & 0xff) != 192 || (b[1] & 0xff) != 168 || (b[2] & 0xff) != 0) return false;
        return new DashcamHisiliconClient(context).getWorkState().isSuccess();
    }
}
