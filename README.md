[![Java CI](https://github.com/Hero-premium/AI-GUI/actions/workflows/build.yml/badge.svg)](https://github.com/Hero-premium/AI-GUI/actions/workflows/build.yml)

# AI-GUI

A layer between Ollama and the user that adds tools and commands and a client, modders are free to add any of those

# how to download it?

go to the [Release page](https://github.com/Hero-premium/AI-GUI/releases) and download the latest release for your OS.

# How to run it?

install [Ollama](https://ollama.com) in case you don't have it, then open a terminal and download a model with chatting
capabilities (e.g. llama3.2:3b or qwen3:4b) using

```
ollama pull <model_name>
```

also in case you don't have a model

now there should be a tray with ollama logo in the mini menu, if there isn't run

```
ollama serve
```

and keep that terminal alive.

**now ollama is running!**

now you may double-click the app, it should start a tray in the mini menu and launch your browser  
with a page like this:

<img width="800" alt="main-screen-ss" src="docs/main-screen-ss.png" />

now that you have everything running, you may chat with the model.

# conversations switching

when you open the website, you'll notice a little arrow in the left upper corner, press it, and it'll open a sidebar,
you'll see a button called `new conversation`, and every other past conversation you had

the title of every conversation is usually the first message you sent, I'll add the ability to rename conversations
soon.

also the thinking process does not survive switching the conversation, I'll make them survive soon as well.

# Information

when you first launch the app, you'll notice it created 2 files, `sqlite.db` and `config.json`,

the first one is where all your conversations are saved, if you delete it **all of your conversations will be deleted**.

the second contains the apps settings, for now it only has one field for now, `serverLan` you may edit the file in notepad or
similar.

if you change the field to true, the server the app started will be available on LAN, so you can use it on your phone
for example.

**but be aware, anyone on your network can connect with no protection, they can see your conversations, chat with the
AIs, and run commands as if they were you**

this app is designed for one person use, if anybody might connect, please leave serverLan false.

# other clients

this app have two more interfaces, one uses normal GUI and the other runs in a terminal

they're `io.github.hero_premium.clients.javafx.JavaFx` and `io.github.hero_premium.clients.ScannerInput`

Open a terminal in the app's folder and add the client's name after the launcher.

Windows:

```
bin\<launcherName>.bat <clientName>
```

macOS/Linux:

```
bin/<launcherName> <clientName>
```

disclaimer: the other two clients are poorly maintained and are missing lots of features.

# extra features

this app supports commands, to see them run

```
/getAllCommands
```

and tools as well, (tools are used by the AI model)

to see them run:

```
/getAllTools
```

# feedback and bugs

feedback, bug reports, and suggestions are more than welcome, for ordinary issues just create a new issue on GitHub with
the how to reproduce it, and preferably a screenshot of the issue.

for security issues or issues that might be sensitive, please DM me privately on Discord (`dragonfire120`).
