# Deep Repository Analysis Guide

Use this guide when the user asks for a detailed, in-depth, or comprehensive
analysis beyond the standard summary.

## Architecture Patterns to Identify

When examining source structure, look for these patterns:

**Layered / MVC**
- Directories named: controllers/, services/, models/, repositories/
- Clear separation between presentation, business logic, and data layers

**Microservices**
- Multiple service directories each with their own build files
- docker-compose.yml with multiple named services
- Separate README files per service

**Monorepo**
- packages/ or apps/ directory containing multiple distinct modules
- Root-level package.json or pom.xml with workspace/module definitions
- Shared lib/ or common/ directory used across modules

**Serverless**
- functions/, handlers/, or lambdas/ directories
- serverless.yml or SAM template files
- Event-driven entry points (no long-running server)

**CLI Tool**
- cmd/ or bin/ directory with command entry points
- Argument parsing libraries in dependencies
- No web server or API dependencies

## Quality Signals

**Positive signals — look for these:**
- Test directories: tests/, __tests__/, spec/, src/test/
- CI/CD configuration: .github/workflows/, Jenkinsfile, .travis.yml
- Linting and formatting config: .eslintrc, checkstyle.xml, .flake8
- Dependency lock files: package-lock.json, poetry.lock, Gemfile.lock
- CONTRIBUTING.md or detailed README with setup instructions
- Semantic versioning in release tags

**Risk signals — flag these:**
- No test files anywhere in the repository
- Hardcoded credentials or API keys in config files
- No dependency lock files (unpredictable builds)
- Very old last commit with many open unresponded issues
- No LICENSE file

## Deep Analysis Output Format

For detailed requests, produce the following structure:

### 1. Executive Summary
Two to three sentences. What does this project do, why does it exist,
and who is it for?

### 2. Technical Architecture
How is the project structured? What architectural pattern is used?
What are the major layers or components?

### 3. Key Components
For each major directory or module:
- What it contains
- What responsibility it owns
- How it connects to the rest of the system

### 4. Data Flow
How does data move through the system from entry point to output?
Trace a representative user request end to end.

### 5. Quality Assessment
Test coverage signals, CI/CD maturity, documentation quality,
dependency health.

### 6. Getting Started
Steps to run locally based on the README. If no README exists,
note this clearly and suggest the developer check package files
for scripts.

### 7. Notable Observations
Interesting design decisions, unusual dependencies, potential
concerns, or anything a developer joining this project should
know upfront.