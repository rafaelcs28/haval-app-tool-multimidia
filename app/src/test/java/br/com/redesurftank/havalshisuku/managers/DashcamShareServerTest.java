package br.com.redesurftank.havalshisuku.managers;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

import org.junit.Test;

public class DashcamShareServerTest {
    private static final String TOKEN = "abcdefghijkmnpqrstuvwxyz23";
    private static final String CLIP = "2026_1208_094112_F.MP4";
    private static final String OTHER = "20261208094112_000123.ts";

    private static Map<String, File> files() {
        Map<String, File> m = new LinkedHashMap<>();
        m.put(CLIP, new File("/sdcard/Dashcam/" + CLIP));
        m.put(OTHER, new File("/sdcard/Dashcam/" + OTHER));
        return m;
    }

    @Test
    public void routeServesPageAndOnlyTheSharedClips() {
        assertEquals("", DashcamShareServer.route("/" + TOKEN + "/", TOKEN, files()));
        assertEquals(CLIP, DashcamShareServer.route("/" + TOKEN + "/" + CLIP + "?x=1", TOKEN, files()));
        assertEquals(OTHER, DashcamShareServer.route("/" + TOKEN + "/" + OTHER, TOKEN, files()));
        assertNull(DashcamShareServer.route("/" + TOKEN + "/2026_1208_094212_F.MP4", TOKEN, files()));
        assertNull(DashcamShareServer.route("/" + TOKEN + "/../Dashcam/" + CLIP, TOKEN, files()));
        assertNull(DashcamShareServer.route("/wrongtoken/" + CLIP, TOKEN, files()));
        assertNull(DashcamShareServer.route("/" + TOKEN, TOKEN, files()));
        assertNull(DashcamShareServer.route("/" + TOKEN + "/", "", files()));
        assertNull(DashcamShareServer.route(null, TOKEN, files()));
    }

    @Test
    public void rangeForms() {
        assertArrayEquals(new long[]{0, 99}, DashcamShareServer.range("bytes=0-99", 1000));
        assertArrayEquals(new long[]{500, 999}, DashcamShareServer.range("bytes=500-", 1000));
        assertArrayEquals(new long[]{900, 999}, DashcamShareServer.range("bytes=-100", 1000));
        assertArrayEquals(new long[]{10, 999}, DashcamShareServer.range(" bytes=10-5000", 1000));
        assertArrayEquals(new long[]{-1, -1}, DashcamShareServer.range("bytes=1000-", 1000));
        assertNull(DashcamShareServer.range("bytes=0-1,5-9", 1000));
        assertNull(DashcamShareServer.range(null, 1000));
        assertNull(DashcamShareServer.range("items=0-1", 1000));
    }

    @Test
    public void pageListsEachClipWithARelativeLink() {
        String page = DashcamShareServer.page(files());
        assertTrue(page.contains("<a href=\"" + CLIP + "\" download>"));
        assertTrue(page.contains("<a href=\"" + OTHER + "\" download>"));
        assertTrue(page.contains("2 vídeos"));
        assertFalse(page.contains("http://"));
    }

    @Test
    public void contentTypeFollowsTheExtension() {
        assertEquals("video/mp2t", DashcamShareServer.contentType(OTHER));
        assertEquals("video/mp4", DashcamShareServer.contentType(CLIP));
        assertEquals("video/quicktime", DashcamShareServer.contentType("a.MOV"));
    }

    @Test
    public void onlyWifiInterfacesAreOffered() {
        assertTrue(DashcamShareServer.isWifiInterface("wlan0"));
        assertTrue(DashcamShareServer.isWifiInterface("wlan1"));
        assertTrue(DashcamShareServer.isWifiInterface("softap0"));
        assertTrue(DashcamShareServer.isWifiInterface("ap0"));
        assertFalse(DashcamShareServer.isWifiInterface("eth0"));
        assertFalse(DashcamShareServer.isWifiInterface("tun0"));
        assertFalse(DashcamShareServer.isWifiInterface("tailscale0"));
        assertFalse(DashcamShareServer.isWifiInterface(null));
    }

    @Test
    public void tokenIsLongAndUrlSafe() {
        String token = DashcamShareServer.newToken(new Random(1));
        assertEquals(26, token.length());
        assertTrue(token.matches("[a-z2-9]+"));
    }
}
