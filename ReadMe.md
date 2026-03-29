# GitHub Repo Summariser — Claude Agent Skill

A custom Claude Agent Skill that reads any GitHub repository and produces a clean, structured summary of what it does, its tech stack, architecture, and how to get started. Scripts are written in Java.

---

## What It Does

When you ask Claude to summarise a GitHub repository, this Skill:

- Fetches repository metadata, README, dependency files, and source structure using the GitHub CLI
- Detects the tech stack automatically (languages, frameworks, infrastructure, databases)
- Produces a structured summary covering purpose, tech stack, architecture, key files, and getting started steps
- Supports deep analysis mode for detailed architectural breakdowns

---

## Prerequisites

- [Claude Code CLI](https://docs.anthropic.com/en/docs/claude-code) — `npm install -g @anthropic-ai/claude-code`
- [Anthropic API Key](https://console.anthropic.com) — set as `ANTHROPIC_API_KEY`
- [GitHub CLI](https://cli.github.com) — authenticated via `gh auth login`
- Java JDK 11 or higher

---

## Project Structure

```
.claude/
└── skills/
    └── github-repo-summariser/
        ├── SKILL.md          ← Skill instructions and trigger description
        ├── ANALYSIS.md       ← Deep analysis guide (loaded on demand)
        └── scripts/
            ├── FetchRepo.java     ← Fetches repo data via GitHub CLI
            ├── FetchRepo.class    ← Compiled (generated after javac)
            ├── DetectStack.java   ← Detects tech stack from repo content
            └── DetectStack.class  ← Compiled (generated after javac)
```

---

## Setup

**1. Clone the repository**
```bash
git clone https://github.com/your-username/github-repo-summariser-skill.git
cd github-repo-summariser-skill
```

**2. Set your Anthropic API key**
```bash
export ANTHROPIC_API_KEY=your-api-key-here
```

**3. Authenticate GitHub CLI**
```bash
gh auth login
```

**4. Compile the Java scripts**
```bash
javac .claude/skills/github-repo-summariser/scripts/DetectStack.java \
      .claude/skills/github-repo-summariser/scripts/FetchRepo.java \
      -d .claude/skills/github-repo-summariser/scripts/
```

---

## Usage

Start Claude Code from the project root:

```bash
claude
```

**Standard summary:**
```
Summarise this repo: https://github.com/josharsh/jfmt
```

**Deep analysis:**
```
Give me a detailed analysis of: https://github.com/josharsh/jfmt
```

---

## How It Works

| File | Role |
|---|---|
| `SKILL.md` | Tells Claude when to trigger the Skill and how to format the output |
| `ANALYSIS.md` | Loaded only for deep analysis requests — provides architecture patterns and quality signal guidance |
| `FetchRepo.java` | Connects to GitHub via the CLI, fetches metadata, README, dependencies, CI/CD signals, and source structure |
| `DetectStack.java` | Scans the fetched content and identifies languages, frameworks, infrastructure tools, and databases |

**FetchRepo** calls **DetectStack** directly as a Java method call — no piping, no separate process. Both files are compiled together and treated as a single program.

---

## Example Output

```
### jfmt

**What it does**
jfmt is a zero-config command-line tool for formatting JSON...

**Tech Stack**
Go · Docker · GitHub Actions

**Architecture Overview**
Flat single-package CLI — all logic lives in main.go...

**Key Files to Know**
- main.go — entire CLI implementation
- go.mod — module definition
- install.sh — shell installer for non-Homebrew users

**Getting Started**
brew install josharsh/tap/jfmt
```

---

## Skill Trigger Phrases

The Skill activates automatically when you use phrases like:

- `Summarise this repo: <url>`
- `What does this project do? <url>`
- `Give me a detailed analysis of: <url>`
- `Explain this codebase: <url>`

---

## Notes

- The `.class` files are excluded from version control via `.gitignore` — compile fresh after cloning
- The Skill works with any public GitHub repository regardless of language or tech stack
- Java is only required to run the scripts — the Skill itself detects all languages
- For private repositories, ensure `gh auth status` shows you are authenticated with the correct account

---

## License

MIT
