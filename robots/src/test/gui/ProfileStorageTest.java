package gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ProfileStorageTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void shouldSaveAndLoadProfile() throws Exception {
        ProfileStorage storage = new ProfileStorage(
                temporaryDirectory.resolve("profile.dat")
        );

        ApplicationProfile profile =
                new ApplicationProfile(
                        100,
                        120,
                        900,
                        700,
                        0,
                        List.of(
                                new WindowProfile(
                                        "game",
                                        true,
                                        20,
                                        30,
                                        500,
                                        400,
                                        false,
                                        false
                                )
                        )
                );

        storage.save(profile);

        assertTrue(storage.exists());

        ApplicationProfile loaded =
                storage.load().orElseThrow();

        assertEquals(100, loaded.getMainWindowX());
        assertEquals(120, loaded.getMainWindowY());
        assertEquals(900, loaded.getMainWindowWidth());
        assertEquals(700, loaded.getMainWindowHeight());
        assertEquals(0, loaded.getMainWindowState());

        assertEquals(1, loaded.getWindows().size());

        WindowProfile window =
                loaded.getWindows().get(0);

        assertEquals("game", window.getWindowId());
        assertTrue(window.isVisible());
        assertEquals(20, window.getX());
        assertEquals(30, window.getY());
        assertEquals(500, window.getWidth());
        assertEquals(400, window.getHeight());
        assertFalse(window.isMaximized());
        assertFalse(window.isIconified());
    }

    @Test
    void shouldReturnEmptyIfProfileDoesNotExist() {
        ProfileStorage storage = new ProfileStorage(
                temporaryDirectory.resolve("missing.dat")
        );

        assertFalse(storage.exists());
        assertTrue(storage.load().isEmpty());
    }
}