# Onyz Agent

Smart AI agent for Android — tasks, habits and work automation.
**Onyz Agent By Sameer · Created by Onyz Team.**

The "brain" is a Supabase Edge Function (`onyz-agent`) with an LLM + tool-calling
system prompt designed by Onyz Team. The app applies the actions the brain decides
(add/complete/delete tasks, create habits, log check-ins, plan the day) and works
offline with a built-in pocket brain.

## Build

```bash
./gradlew :app:assembleRelease   # app/build/outputs/apk/release/app-release.apk
```

## Brain

`Brain.FUNCTION_URL` → Supabase Edge Function. Set the `LLM_API_KEY` secret on the
hosting project to enable the full LLM brain; without it the function serves a
rule-based pocket brain so commands keep working.
