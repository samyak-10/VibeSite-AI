
package com.samyak.vibesiteai.tools;

import com.samyak.vibesiteai.workspace.WorkspaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class WebsiteTools {

    private final WorkspaceService workspaceService;

    @Tool(description = """
            Creates a new directory inside the VibeSite workspace.
            Use this before creating files for a new website project.
            Example: portfolio-website
            """)
    public String createDirectory(
            @ToolParam(description = "Relative directory path, for example portfolio-website")
            String path) {

        try {
            Path directory = workspaceService.resolveSafePath(path);

            Files.createDirectories(directory);

            return "Directory created successfully: " + path;

        } catch (IOException | IllegalArgumentException exception) {
            return "Failed to create directory: " + exception.getMessage();
        }
    }

    @Tool(description = """
            Creates or overwrites a text file inside the VibeSite workspace.
            Use this to generate HTML, CSS and JavaScript files.
            Parent directories are created automatically.
            Example: portfolio-website/index.html
            """)
    public String writeFile(
            @ToolParam(description = "Relative file path, for example portfolio-website/index.html")
            String path,

            @ToolParam(description = "Complete file content to write")
            String content) {

        try {
            Path file = workspaceService.resolveSafePath(path);

            if (file.getFileName() == null) {
                return "Invalid file path.";
            }

            Path parent = file.getParent();

            if (parent == null) {
                return "Invalid file path: parent directory is missing.";
            }

            Files.createDirectories(parent);

            // Resolve again after creating parent directories.
            file = workspaceService.resolveSafePath(path);

            if (Files.isDirectory(file, LinkOption.NOFOLLOW_LINKS)) {
                return "Cannot write to a directory: " + path;
            }

            if (Files.isSymbolicLink(file)) {
                return "Symbolic links are not allowed.";
            }

            Files.writeString(
                    file,
                    content,
                    StandardCharsets.UTF_8
            );

            return "File written successfully: " + path;

        } catch (IOException | IllegalArgumentException exception) {
            return "Failed to write file: " + exception.getMessage();
        }
    }

    @Tool(description = """
            Reads the contents of an existing file inside the VibeSite workspace.
            Use this to inspect and verify generated HTML, CSS and JavaScript files.
            """)
    public String readFile(
            @ToolParam(description = "Relative file path, for example portfolio-website/index.html")
            String path) {

        try {
            Path file = workspaceService.resolveSafePath(path);

            if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) {
                return "File does not exist or is not a regular file: " + path;
            }

            return Files.readString(file, StandardCharsets.UTF_8);

        } catch (IOException | IllegalArgumentException exception) {
            return "Failed to read file: " + exception.getMessage();
        }
    }

    @Tool(description = """
            Lists all files and directories inside a website project.
            Use this to verify which website files have been generated.
            Example: portfolio-website
            """)
    public String listFiles(
            @ToolParam(description = "Relative project directory path")
            String path) {

        try {
            Path directory = workspaceService.resolveSafePath(path);

            if (!Files.isDirectory(directory, LinkOption.NOFOLLOW_LINKS)) {
                return "Directory does not exist: " + path;
            }

            try (var files = Files.walk(directory)) {

                String result = files
                        .filter(file -> !file.equals(directory))
                        .filter(file -> !Files.isSymbolicLink(file))
                        .map(workspaceService.getWorkspaceRoot()::relativize)
                        .map(Path::toString)
                        .sorted(Comparator.naturalOrder())
                        .collect(Collectors.joining("\n"));

                return result.isBlank()
                        ? "The directory is empty."
                        : result;
            }

        } catch (IOException | IllegalArgumentException exception) {
            return "Failed to list files: " + exception.getMessage();
        }
    }
}
