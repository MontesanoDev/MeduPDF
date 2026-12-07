<div align="center">
  <img src="src/main/resources/icons/medupdf.svg" alt="MeduPDF Logo" width="160" />
  <h1>MeduPDF</h1>
  <p><strong>Your PDFs. Your privacy. Your rules.</strong></p>
  <p>Zero cloud. Zero tracking. Zero Electron.</p>
  
  <img src="https://img.shields.io/badge/Java-25-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 25" />
  <img src="https://img.shields.io/badge/Privacy-First-blue?style=for-the-badge&logo=shield&logoColor=white" alt="Privacy First" />
  <img src="https://img.shields.io/badge/License-GPL_3.0-lightgrey?style=for-the-badge" alt="License" />
</div>

<div align="center">
  <img src="https://github.com/user-attachments/assets/f335d4cb-08c5-428e-aaeb-16b096465c2d" alt="MeduPDF UI Demo" width="800"/>
  <p><i>Yes, this is a Java desktop app. No, really.</i></p>
</div>

## Why does it exist? 

I’ve always used cloud-based sites to manage my PDFs out of laziness and for speed, but I’ve always found the PDF landscape to be a wasteland of clunky software, privacy-invasive solutions, or worse, malware. 

MeduPDF doesn’t pretend to take on the cloud giants (I’m just one guy, after all). It was born during a winter semester by a university student who was tired of software spying on his documents, tuition payments, and private data. That’s why, in my spare time and without any grand ambitions, I started working on a project aimed at respecting the user.

## MeduPDF 0.2.0

  **MeduPDF** is a native, lightweight desktop application designed to handle common PDF tasks without compromising your privacy.

  Everything runs **100% locally on your machine**. No internet connection required. Your files never leave your disk.

### Run a release

Choose your platform on [GitHub Releases](https://github.com/MontesanoDev/MeduPDF/releases/latest). Portable archives include Java. The smaller JAR downloads include JavaFX and the PDF libraries and require an installed Java 25 or later matching the listed architecture.

| Platform | Open after extracting the portable archive | Run the smaller JAR |
|---|---|---|
| Windows x64 | `MeduPDF.exe` (ZIP) | `java -jar MeduPDF-0.2.0-windows-x64.jar` |
| Linux x64 | `bin/MeduPDF` (tar.gz) | `java -jar MeduPDF-0.2.0-linux-x64.jar` |
| macOS Apple Silicon | `MeduPDF.app` (ZIP) | `java -jar MeduPDF-0.2.0-macos-arm64.jar` |
| macOS Intel | `MeduPDF.app` (ZIP) | `java -jar MeduPDF-0.2.0-macos-x64.jar` |

The macOS apps are ad-hoc signed. Apple Gatekeeper may prompt or block the first launch because the apps are not notarized. Each download has a matching SHA-256 checksum.

### Features
* **Merge:** Combine multiple PDF files into a single document effortlessly.
* **Split:** Extract specific pages or divide a document into multiple independent files.
* **Flatten:** Make filled form fields static, so values can't be modified after sharing — ideal for sealing completed forms and contracts.
* **PDF Info:** Inspect a PDF's metadata, security settings, embedded JavaScript, attachments, form fields and more — so you can actually verify what's inside before signing, sharing or trusting it.
* **Clean Metadata:** Strip out sensitive or tracking metadata (Author, Software, OS) before sharing.
* **PDF to JPEG:** High-quality conversion of your documents into images.
* **Protect:** Secure your documents with strong encryption and passwords.
* **Unlock:** Remove passwords from PDFs (if you have the original password, of course).

Passwords are always masked and cannot be copied to clipboard. This is not a missing feature — it's a deliberate choice. If you're encrypting sensitive documents, you probably don't want your password visible on screen.

---

  ## Data & Privacy

  MeduPDF itself does not collect, transmit, or persist user data.

  By design, MeduPDF includes:

  - No telemetry
  - No analytics
  - No crash reporting
  - No update checks
  - No accounts
  - No cloud upload
  - No background services
  - No application database
  - No document history
  - No persistent MeduPDF log files

  MeduPDF only accesses files explicitly selected by the user through the file chooser or drag-and-drop. All operations run locally and write new output files without overwriting
  the originals.

  Note: the Java runtime, JavaFX, the operating system, or PDFBox may create their own technical caches or diagnostics outside MeduPDF's application logic.


## Under the Hood
MeduPDF is written in **Pure Java 25**, uses **JavaFX** (yes, in 2026), and [AtlantaFX](https://github.com/mkpaz/atlantafx) for the UI. The engine powering the PDF logic is **Apache PDFBox**.

To keep things light, MeduPDF uses vector iconography directly embedded in the CSS (`-fx-shape`):
* Icons: [Material Symbols](https://fonts.google.com/icons) by Google (licensed under Apache 2.0).

### Prerequisites
* JDK 25+

### Getting Started
Clone the repo and run:

```bash
./mvnw javafx:run
```

On Windows:

```powershell
.\mvnw.cmd javafx:run
```

To build the executable JAR for your platform, run `./mvnw -Pstandalone clean package` (on Windows, `.\mvnw.cmd -Pstandalone clean package`). Start it with `java -jar target/MeduPDF-0.2.0-standalone.jar`.

## Contributing
PRs are welcome but the feature scope is closed. Bug fixes, UX polish, translations, performance tweaks and Linux fixes are all fair game. New PDF operations and anything that talks to the network are not.

Read [CONTRIBUTING.md](CONTRIBUTING.md) before opening a PR.

## AI Disclosure
The project isn't "vibe-coded". I used AI to help with translations, review some logic (since I was busy failing my Calculus exam), and polish a few bits here and there so you know who to blame if you lose your thesis! 

If you have any questions, please email: **info@leonardomontemurro.it**

## License
This project is licensed under the GNU General Public License v3.0 - see the [LICENSE](LICENSE) file for details.

MeduPDF bundles four weights of Inter for its interface (Regular, Medium, SemiBold, and Bold). The fonts are copyright © 2016 The Inter Project Authors and are distributed under the [SIL Open Font License 1.1](src/main/resources/fonts/LICENSE.txt).
