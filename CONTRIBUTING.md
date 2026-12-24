# Contributing to Grit

Thank you for your interest in contributing to Grit! appreciate your support.

## How to Contribute
1. **Fork the Repository:** Fork the repository to your own GitHub account.
2. **Create a Branch:** Create a new branch for your feature or bug fix from `dev`. Use a 
   descriptive name, such as `feat/add-new-feature` or `fix/resolve-issue-123`.
3. **Make Your Changes:** Make your changes to the codebase.
4. **Submit a Pull Request:** Once you're ready, submit a pull request from your branch to the `dev`
   branch of the main repository. Please reference the issue you created in your pull request 
   description.

## Pull Request Guidelines
*   Ensure your code follows the existing style and conventions.
*   Write clear and concise commit messages.
*   Make sure your changes are well-tested.

I'll review your pull request as soon as possible. Thank you for your contribution!

## Overview of modules
* `:androidApp` : Builds the Android app, contains code for widgets and Android-specific 
  implementations.
* `:shared:ui` : Multiplatform UI module containing all presentation logic, Jetpack Compose UI for 
  habits and tasks, and shared components.
* `:shared:logic` : Multiplatform logic module containing implementations of business logic from 
  core
* `:shared:core` : Multiplatform core module containing domain models, repository interfaces, etc.
* `:desktopApp` : Builds the desktop app, Only use for Hot Reload and Testing Features

```shell
./gradlew :desktopApp:hotRunJvm --auto
```

## Compose Guidelines
* Expose a `Modifier` for each composable
* Write Previews for significant composables (components, etc.), Make it a private function in the 
  same file as the composable
* Run spotless `./gradlew spotlessApply` before making a commit
