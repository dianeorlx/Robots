package gui;

import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

public final class ProfileStorage {
    private final Path profilePath;

    public ProfileStorage(Path profilePath) {
        this.profilePath = profilePath;
    }

    public boolean exists() {
        return Files.exists(profilePath);
    }

    public void save(ApplicationProfile profile)
            throws IOException {

        Path parent = profilePath.getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        try (OutputStream output =
                     Files.newOutputStream(profilePath);
             ObjectOutputStream objectOutput =
                     new ObjectOutputStream(output)) {

            objectOutput.writeObject(profile);
        }
    }

    public Optional<ApplicationProfile> load() {
        if (!exists()) {
            return Optional.empty();
        }

        try (
                InputStream input =
                        Files.newInputStream(profilePath);
                ObjectInputStream objectInput =
                        new ObjectInputStream(input)
        ) {
            Object object = objectInput.readObject();

            if (object instanceof ApplicationProfile profile) {
                return Optional.of(profile);
            }

            return Optional.empty();
        } catch (
                IOException
                | ClassNotFoundException
                | ClassCastException exception
        ) {
            return Optional.empty();
        }
    }
}