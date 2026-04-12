package com.learninglogs.utils;

import jakarta.servlet.http.Part;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;

// ============================================================
// TODO 1: Add deleteImage Method
// ============================================================
// When a user uploads a NEW image while editing an entry, the
// OLD image file should be deleted from disk to avoid orphaned
// files filling up storage.
//
// Add this method to the ImageUtil class (after uploadImage):
//
//   public static void deleteImage(String imagePath) {
//       if (imagePath == null || imagePath.isEmpty()) {
//           return;
//       }
//       if (imagePath.equals("static/images/book.png")) {
//           return;
//       }
//       String uploadPath = System.getProperty("user.home") + File.separator + "learning-logs-uploads";
//       File file = new File(uploadPath + File.separator + imagePath);
//       if (file.exists()) {
//           file.delete();
//       }
//   }
//
// WHY check for book.png: The default fallback image is a
// shared static asset — deleting it would break ALL entries
// that use the default image.
//
// WHY user.home path: Same as uploadImage — files are stored
// in the external folder ~/learning-logs-uploads/, so we need
// the same path to find and delete them.
// ============================================================

// ============================================================
// TODO 5: Add JavaDoc Comments
// ============================================================
// JavaDoc is Java's standard documentation format. It uses
// special comment syntax (/** ... */) that tools can parse
// to generate HTML documentation.
//
// Add these JavaDoc comments to the ImageUtil class:
//
// Class-level (before "public class ImageUtil"):
//
//   /**
//    * Utility class for handling image file uploads.
//    *
//    * <p>Provides methods to upload image files to an external
//    * folder and delete previously uploaded images.
//    * Supported formats: JPG, JPEG, PNG.</p>
//    *
//    * <p><strong>Note:</strong> Files are stored in
//    * {@code ~/learning-logs-uploads/} (outside the project).
//    * They persist across {@code mvn clean} rebuilds.</p>
//    */
//
// Before uploadImage method:
//
//   /**
//    * Saves an uploaded image file to the external uploads folder.
//    *
//    * @param imagePart the file part from the multipart form submission
//    * @return the filename (e.g., "2025-04-10_cat.jpg"),
//    *         or {@code null} if the file is invalid or the upload fails
//    */
//
// Before deleteImage method:
//
//   /**
//    * Deletes a previously uploaded image file from the external folder.
//    *
//    * <p>Safely skips deletion if the path is null, empty, or points
//    * to the default fallback image (static/images/book.png).</p>
//    *
//    * @param imagePath the filename of the image to delete
//    */
//
// KEY JAVADOC TAGS:
//   @param  — describes a method parameter
//   @return — describes what the method returns
//   @throws — describes exceptions (not needed here)
//   {@code} — formats text as code in the generated docs
//   <p>     — paragraph break in the description
// ============================================================

public class ImageUtil {

    public static String uploadImage(Part imagePart) {
        String fileName = imagePart.getSubmittedFileName();
        if (fileName == null || fileName.isEmpty()) {
            return null;
        }

        String extension = fileName.substring(fileName.lastIndexOf(".")).toLowerCase();
        if (!extension.equals(".jpg") && !extension.equals(".jpeg") && !extension.equals(".png")) {
            return null;
        }

        String uniqueName = LocalDateTime.now().toString().replace(":", "-") + "_" + fileName;

        String uploadPath = System.getProperty("user.home") + File.separator + "learning-logs-uploads";
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        try {
            imagePart.write(uploadPath + File.separator + uniqueName);
            return uniqueName;
        } catch (IOException e) {
            System.out.println("Error uploading image: " + e.getMessage());
            return null;
        }
    }
}
