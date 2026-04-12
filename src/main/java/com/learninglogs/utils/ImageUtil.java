package com.learninglogs.utils;

import jakarta.servlet.ServletContext;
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
//   public static void deleteImage(String imagePath, ServletContext context) {
//       if (imagePath == null || imagePath.isEmpty()) {
//           return;
//       }
//       if (imagePath.equals("static/images/book.png")) {
//           return;
//       }
//       String storePath = context.getRealPath("");
//       File file = new File(storePath + File.separator + imagePath);
//       if (file.exists()) {
//           file.delete();
//       }
//   }
//
// WHY check for book.png: The default fallback image is a
// shared static asset — deleting it would break ALL entries
// that use the default image.
//
// WHY use getRealPath: Same reason as uploadImage — files are
// stored in the deployment folder, so we need the absolute
// path to find and delete them.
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
//    * <p>Provides methods to upload image files to the server's
//    * deployment folder and delete previously uploaded images.
//    * Supported formats: JPG, JPEG, PNG.</p>
//    *
//    * <p><strong>Note:</strong> Files are stored in the deployment
//    * folder (target/) and will be deleted on {@code mvn clean}.
//    * Production applications should use external storage.</p>
//    */
//
// Before uploadImage method:
//
//   /**
//    * Saves an uploaded image file to the server's photos directory.
//    *
//    * @param imagePart the file part from the multipart form submission
//    * @param context   the servlet context, used to resolve the deployment path
//    * @return the relative file path (e.g., "photos/2025-04-10_cat.jpg"),
//    *         or {@code null} if the file is invalid or the upload fails
//    */
//
// Before deleteImage method:
//
//   /**
//    * Deletes a previously uploaded image file from the server.
//    *
//    * <p>Safely skips deletion if the path is null, empty, or points
//    * to the default fallback image (static/images/book.png).</p>
//    *
//    * @param imagePath the relative path of the image to delete
//    * @param context   the servlet context, used to resolve the deployment path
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

    public static String uploadImage(Part imagePart, ServletContext context) {
        String fileName = imagePart.getSubmittedFileName();
        if (fileName == null || fileName.isEmpty()) {
            return null;
        }

        String extension = fileName.substring(fileName.lastIndexOf(".")).toLowerCase();
        if (!extension.equals(".jpg") && !extension.equals(".jpeg") && !extension.equals(".png")) {
            return null;
        }

        String uniqueName = LocalDateTime.now().toString().replace(":", "-") + "_" + fileName;

        String storePath = context.getRealPath("");
        String uploadFolder = "photos";
        File uploadDir = new File(storePath + File.separator + uploadFolder);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        String filePath = uploadFolder + File.separator + uniqueName;

        try {
            imagePart.write(storePath + File.separator + filePath);
            return filePath;
        } catch (IOException e) {
            System.out.println("Error uploading image: " + e.getMessage());
            return null;
        }
    }
}
