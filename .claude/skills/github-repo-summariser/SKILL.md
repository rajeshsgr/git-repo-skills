---
name: github-repo-summariser
description: Reads a GitHub repository and produces a structured summary of what it does, its tech stack, architecture, and how to get started. Use when the user shares a GitHub URL, mentions a repo they want to understand, or asks what a project does.
---

# GitHub Repository Summariser

## Quick Start

When given a GitHub repository URL or an owner/repo reference:

**Step 1 — Extract the repo identifier**
From a URL like `https://github.com/anthropics/claude-code`,
extract `anthropics/claude-code`.

**Step 2 — Fetch repository data**
```bash
bash .claude/skills/github-repo-summariser/scripts/fetch_repo.sh owner/repo
```

The script auto-compiles `DetectStack.java` on first run if needed,
then fetches metadata, root structure, README, dependency files,
CI/CD signals, and runs stack detection — all in one pass.

**Step 3 — Analyse and summarise**
Use the output to produce the standard summary below.

## Standard Summary Format

Always structure your summary as follows:

---
### [Repository Name]

**What it does**
One clear paragraph describing the project's purpose —
what problem it solves and who it is for.

**Tech Stack**
[Output from DetectStack — languages, frameworks, infrastructure, databases]

**Architecture Overview**
How the project is structured. Key directories and their responsibilities.
Any notable patterns: microservices, monorepo, CLI, REST API, serverless, etc.

**Key Files to Know**
- `path/to/file`: what it does
- `path/to/file`: what it does
(List 3-5 of the most important entry points or configuration files)

**Getting Started**
Steps to run locally, pulled directly from the README.
If no README exists, note this and list any scripts found in package.json
or Makefile as a starting point.

**Notable Details**
Anything worth flagging: interesting design decisions, notable dependencies,
test coverage signals, CI/CD maturity, or anything a new developer
should know upfront.
---

## Handling Edge Cases

**Private or inaccessible repo**
Report the access error clearly. Suggest the user run `gh auth status`
to verify authentication and confirm they have access to the repository.

**No README found**
Rely on root structure and dependency files for the summary.
Note the absence of a README explicitly in the output.

**Very large repository**
Focus on root structure and key config files. Do not attempt to read
all source files. Note that the summary is based on top-level signals.

**Monorepo detected**
List each package or app directory with a one-line description of each.
Note clearly that this is a monorepo rather than a single application.

**Compilation error on first run**
If DetectStack.java fails to compile, report the error and check that
JDK 11 or higher is installed with `java -version` and `javac -version`.

## Deep Analysis

For detailed or in-depth requests, first read the analysis guide:
```bash
cat .claude/skills/github-repo-summariser/ANALYSIS.md
```
Then follow the deep analysis output format described there.