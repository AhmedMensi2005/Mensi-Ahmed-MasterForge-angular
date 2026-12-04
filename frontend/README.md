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
- `/auth/login` and `/auth/register` — login and registration forms connected to the backend API.

## Authentication API

The login and registration pages call `POST /api/auth/login` and `POST /api/auth/register`. The returned bearer token is kept in `sessionStorage`; the auth interceptor sends it to `GET /api/auth/me` to restore the current profile and populate the navbar/profile page. Signing out clears the token.

For local development, `npm start` proxies `/api` to `http://localhost:8080` using `proxy.conf.json`. The production Nginx configuration proxies `/api` to the backend container.

## Build and tests

```bash
npm run build
npm test
```

## Design references

Global design tokens are defined in `src/styles.css`. Space Grotesk and Inter are loaded from [Google Fonts](https://fonts.google.com/).
