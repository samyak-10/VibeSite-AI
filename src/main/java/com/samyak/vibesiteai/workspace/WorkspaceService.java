
package com.samyak.vibesiteai.workspace;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class WorkspaceService {

    private final Path workspaceRoot;

    public WorkspaceService(
            @Value("${vibesite.workspace.root}") String rootDirectory) {

        try {
            Path configuredPath = Paths.get(rootDirectory)
                    .toAbsolutePath()
                    .normalize();

            Files.createDirectories(configuredPath);

            this.workspaceRoot = configuredPath.toRealPath();

        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Could not initialize VibeSite workspace",
                    exception
            );
        }
    }

    public Path resolveSafePath(String relativePath) {

        if (relativePath == null || relativePath.isBlank()) {
            throw new IllegalArgumentException(
                    "File path cannot be empty"
            );
        }

        Path requestedPath = Paths.get(relativePath);

        if (requestedPath.isAbsolute()) {
            throw new IllegalArgumentException(
                    "Absolute paths are not allowed"
            );
        }

        Path resolvedPath = workspaceRoot
                .resolve(requestedPath)
                .normalize();

        if (!resolvedPath.startsWith(workspaceRoot)) {
            throw new IllegalArgumentException(
                    "Access outside the workspace is not allowed"
            );
        }

        Path currentPath = workspaceRoot;

        for (Path segment : workspaceRoot.relativize(resolvedPath)) {

            currentPath = currentPath.resolve(segment);

            if (Files.isSymbolicLink(currentPath)) {
                throw new IllegalArgumentException(
                        "Symbolic links are not allowed"
                );
            }
        }

        return resolvedPath;
    }

    public Path getWorkspaceRoot() {
        return workspaceRoot;
    }
}
