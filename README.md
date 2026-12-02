<img width="1376" height="705" alt="Curious Logo" src="https://github.com/user-attachments/assets/75b39d85-fc8e-48a6-ae97-87da48b2d6be" />

# curious-caretaker

Curious Caretaker is a 2D puzzle RPG developed in JavaFX for the SE220 Object-Oriented Programming II course. Players guide a curious alien across three troubled worlds — a corrupted robot, an outer planet's dying garden and a busy hospital ward — picking up, carrying and delivering items to restore each one.

------------------------------------------------------------------------------------------------------------------------------------------

# Features & Gameplay

All three main levels reuse the same item system (`Item` → `Collectable` / `DropZone`), each adding its own rules:

* **Cybersecurity Level:** Inside a corrupted robot, sort scattered files into the right bins — safe files to **Save**, damaged files to **Recycle**, corrupted files to **Biohazard**. A wrong bin costs a heart.
* **Garden Level:** Fill a bucket at the well and water every wilted plant until it blooms, while avoiding oil spills and sludge.
* **Hospital Ward Level:** Talk to patients as they call for help, fetch the supply they need from its station and treat them before their timer runs out. Wrong items go in the biohazard bin.
* **Secret Level (???):** Unlocks once every other level has been won.

Other features:

* 3 hearts per level, a level timer and mistake tracking
* Story dialogue with character portraits
* Player accounts with an "alien test" login check, best times, leaderboards and run history
* Levels unlock in order as you win them
* Music for the menu and each level, plus a hurt sound

# Controls

| Key | Action |
|-----|--------|
| W A S D | Move |
| J | Interact (pick up, drop, talk, treat, fill, water) |
| Space | Next line of dialogue |
| M | Pause / resume |
| R | Restart the level |

# Tech Stack

* Language: Java 8 (JDK 1.8)
* Framework: JavaFX (Canvas / GraphicsContext, AnimationTimer, Media / AudioClip)
* Design: inheritance-based object-oriented design (`Item` → `Collectable` / `DropZone` → `Patient`, `Level` → `GardenLevel` / `WardLevel` / `SpaceLevel`), with `LevelBuilder` creating every level
* Accounts and scores are saved locally in a `CuriousCaretaker` folder in the user's home directory (passwords are salted and SHA-256 hashed)

# How to Run

1. Open the project in NetBeans with JDK 1.8 (JavaFX included).
2. Run **Clean and Build**, then **Run Project** (F6).


## Project Structure

```text
src/curiouscaretaker/
├── Main.java              # Window and game loop only
├── core/                  # InputHandler, SoundManager, PlayerData (accounts + saved scores)
├── level/                 # Level (the rules), GardenLevel, WardLevel, SpaceLevel (levels with special rules), LevelBuilder (what goes where)
├── ui/                    # Hud (top bar, pause screen, [J] hints), StartMenu (login, levels, scores), DialogueManager, Dialogues
├── entities/              # Player, Item, Collectable, DropZone, Patient, Hazard
├── playerSprites/         # Player animations and dialogue portraits
├── uiSprites/             # Buttons, hearts, speech bubble and the pixel font
│   └── captcha/           # Pictures for the "prove you are an alien" login check
├── sounds/                # Menu and level music, hurt sound
└── levelSprites/          # One folder per level: background + its sprites
    ├── cyber/
    ├── garden/
    ├── ward/
    └── space/
```
