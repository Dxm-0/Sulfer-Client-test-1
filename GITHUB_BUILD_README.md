# Sulfer Client — build with GitHub Actions

This project includes a GitHub Actions workflow that compiles the Fabric mod using Java 21 and Gradle.

## Build it

1. Create a new repository on GitHub (for example, `sulfer-client`). You do not need to add a README or license there.
2. Extract this ZIP on your computer.
3. Open the extracted `sulfer-client` folder. It contains `build.gradle`, `gradle.properties`, and `.github/workflows/build.yml`.
4. Upload **the contents of that folder** to the root of your GitHub repository (not an extra enclosing `sulfer-client` folder). Commit the files to the `main` branch.
5. On GitHub, open the repository's **Actions** tab. Select **Build Fabric mod** if needed, then open the latest run.
6. When the run finishes successfully, scroll to **Artifacts** and download **sulfer-client-jars**.
7. Extract the artifact. Use `sulfer-client-1.0.0.jar` in your Minecraft `mods` folder. The `-sources.jar` is only source code and is not the mod to install.

You can also run the workflow manually from **Actions → Build Fabric mod → Run workflow** after the files are uploaded.

The workflow is configured for the project's existing Minecraft 1.21.11 / Fabric settings and Java 21. It does not change the mod's source code.
