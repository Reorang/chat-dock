# Submitting Chat Dock to the RuneLite Plugin Hub

Delete this file before you push, or leave it: the hub ignores it.

## 1. Fill in your name

In `runelite-plugin.properties`, change `author=you` to your GitHub username.

## 2. Put the code on GitHub

1. Make a **public** GitHub repo called `chat-dock`.
2. Push this folder to it. `.gitignore` already leaves out `build/`, `.gradle/` and `.idea/`.
3. Copy the full 40-character hash of the commit you pushed.

## 3. Open a pull request to runelite/plugin-hub

1. Fork https://github.com/runelite/plugin-hub
2. In your fork, add a new file `plugins/chat-dock` with exactly this
   (put in your username and commit hash):

   ```
   repository=https://github.com/YOUR_USERNAME/chat-dock.git
   commit=PASTE_40_CHARACTER_COMMIT_HASH
   ```

3. Open a pull request from your fork to `runelite/plugin-hub`.
   Suggested title: `Add Chat Dock`

Suggested PR description:

> Chat Dock shows the game chat in a read-only panel docked below the game
> view. It is meant for Fixed + Stretched mode with "Keep aspect ratio" on,
> where a tall window leaves an unused black band under the game. It only
> displays ChatMessage events the client already receives; it sends no input
> and adds no information the player can't already see.

## 4. Updating later

Push the change to your repo, then edit `plugins/chat-dock` in your plugin-hub
fork to the new commit hash and open another pull request.

## What reviewers may push back on

The panel is added to RuneLite's client panel (BorderLayout.SOUTH of the
component that holds the game). That is not an official plugin API. If
reviewers ask for a change, the official alternative is a sidebar panel
(NavigationButton + PluginPanel), which docks on the right instead of below.
