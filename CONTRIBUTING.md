# Contributing to Meteor-I18n

English | [简体中文](/docs/zh_cn/CONTRIBUTING.md) | [繁體中文](/docs/zh_tw/CONTRIBUTING.md)

This document describes my expectations for pull requests and translation submissions. Maintainer review time is a limited resource — in this fork, xjjakm is the only maintainer — so PRs that do not meet these requirements may be closed without a detailed review.

## Before you start

**Bugs:** check the existing issues first. A bug-fix PR should link its issue or include reproduction steps.

**Small fixes** (typos, obvious bugs) can be submitted directly through the pull request system.

**Translations:** you are responsible for your translation — see [Translations](#translations).

### Overview

This is a translation addon for [Meteor Client](https://github.com/MeteorDevelopment/meteor-client/). Most of the code was written with LLMs, so LLM-generated code is allowed.

## Standards

- Never commit IDE or system files. Add them to your local `.gitignore` instead.
- Match the surrounding code. Prefer readability over compactness.
- Keep PRs focused: one logical change per PR. Do not include unrelated formatting or refactoring.
- Do not let AI create pull requests, and do not let commits show AI as the author. Make sure the commit history shows a valid username.
- Comments in code should be in Chinese (LLMs may write them for you).
- Log output should be in English.

### Pull request requirements

Every PR must:

- Build locally with `./gradlew build`.
- Be tested in-game by the author, with the results included in the PR (see below).
- Target the `master` branch.

## Title

PRs are squash-merged, so the title becomes the commit message on `master`. Please use a short [Conventional Commits](https://www.conventionalcommits.org/)-style prefix, e.g. `feat: update version`, `docs: update README`.

- `feat`: new feature or module
- `fix`: bug fix
- `refactor`: code change with no behavior change
- `docs`: documentation only
- `build`: Gradle, dependencies, CI
- `chore`: other maintenance (cleanup, version bumps)

These are recommendations, not requirements; the maintainer may rename the PR when merging.

## Testing

Provide in-game screenshots, along with the mods you used and their versions, and the jar you built.

If a mod you used is obscure or is not part of the main build, provide a download link.

## Translations

- When adding new keys, check every key name and make sure everything that should be translated is translated. The author only maintains `zh_cn` and `zh_tw`; translations for other languages are not the author's responsibility. Do not add insulting words.
- Add yourself in `"about.thisplugin.othertranslators": "{language name} translator: {your name}"`.
- You must state in the PR which existing translations you modified and which ones you added.
- Order keys as A-B-C-...-a-b-c.
- When adding translations for a new addon, provide the addon's download link.
- If the translation requires code changes, be sure to explain what they do.
- If you used AI, you do not need to tell me — just make sure you understand it yourself.

## Adding compatibility for an addon

I do not add compatibility for Meteor forks (except version bumps), for example [Asteroid](https://modrinth.com/mod/asteroid).

When doing this, provide the addon's download link, your solution, and the new language keys.

## Backwards compatibility

Not allowed.

## Review process

Respond to review comments promptly. Push fixes as new commits; the maintainer may squash them when merging.

The maintainer may request changes, reject a PR, or rewrite parts of it. A merged PR is not guaranteed to be maintained by the maintainer in the future, so be prepared to receive follow-up bug reports about your changes.

## License

Contributions are licensed under GPL-3.0. Do not submit copied code from projects with incompatible licenses.
