# NutriChat

High-level snapshot of the Android app and how it is structured.

## What's inside
- Jetpack Compose single-activity app with a NavHost split into Auth, Onboarding, and Main graphs.
- Bottom navigation drives Home, Chat, Favorites, and Profile; detail screens sit on top and hide the bar.
- Firebase Auth for identity, Firestore for preferences and recipes, Gemini 2.5 Flash via Firebase AI SDK for generation.

## Core features
- Email sign up/login/logout plus a five-step onboarding that captures dietary preferences, allergies, medical flags, health goals, cuisines, cook time, skill level, and servings.
- Personalized Home feed of AI-generated recipe cards with imagery, tags, time, calories, difficulty, servings, and search/refresh controls.
- Chat assistant that answers recipe questions, suggests ideas, and can return structured recipe cards; user/AI bubbles with optional attachments.
- Favorites list powered by a heart toggle on cards and a dedicated screen showing saved recipes.
- Profile with user identity, preference summary/actions, settings stub, and sign-out.
- Recipe detail view with hero image, tags, prep/cook time, difficulty, servings, ingredients, instructions, and nutrition tabs.

## App format
- Flow: Auth → Onboarding wizard → Main scaffold with bottom tabs; recipe detail opens as a pushed screen.
- Visual language: green primary on light backgrounds, rounded cards, chips for filters/preferences, scaffolded top/bottom bars.
- Data shape: user + preferences stored under `users/{uid}`; recipes in `users/{uid}/recipes` include nutrition, tags, serving size, favorite flag; chat messages track role/content with optional attached recipe id.
- AI path: prompts merge saved preferences with chat/home requests; responses are parsed into structured `Recipe` objects, saved to Firestore, and streamed back to Compose UI.
- Optional image generation feeds `imageUrl` on recipes for richer cards while falling back to placeholders if absent.
