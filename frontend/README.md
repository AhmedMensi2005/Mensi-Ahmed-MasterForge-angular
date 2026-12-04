# MasterForge Frontend

Angular frontend for the MasterForge learning platform. The current UI includes the General Master skill overview, joined classes, profile, a separate page for previewing and choosing the main page's skill-card style, and validated login/register form previews.

## Run locally

From this directory:

```bash
npm install
npm start
```

Open `http://localhost:4200`.

## Routes

- `/` redirects to `/main/master`.
- `/main/master` — General Master.
- `/main/classes` — joined classes.
- `/main/profile` — profile.
- `/main/suggestions` — preview and select the General Master skill-card style.
- `/auth/login` and `/auth/register` — form validation previews. Authentication is not connected to the API yet.

## Build and tests

```bash
npm run build
npm test
```

## Design references

Global design tokens are defined in `src/styles.css`. Space Grotesk and Inter are loaded from [Google Fonts](https://fonts.google.com/).
