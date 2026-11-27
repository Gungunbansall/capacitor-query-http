# capacitor-query-http

A small Capacitor 8 plugin that sends HTTP requests with **any method**, including `QUERY`, on Android.

## Why

With CapacitorHttp enabled, Capacitor sends requests through Android's `HttpURLConnection`, which only accepts the standard methods (GET, POST, PUT, …) and throws on `QUERY`. This plugin sends the request with OkHttp instead, which accepts any method name.

## Install

```sh
npm install ../capacitor-query-http   # path to this folder
npx cap sync android
```

Capacitor registers the plugin automatically on sync; no `MainActivity` changes are needed.

## Usage

```js
import { QueryHttp } from 'capacitor-query-http';

const res = await QueryHttp.request({
  method: 'QUERY',
  url: 'https://api.example.com/items',
  headers: { 'Content-Type': 'application/json' },
  data: JSON.stringify({ filters: {} }),   // body as a string
  timeout: 30000,                          // ms; 0 = no timeout
});
// res = { status: 200, headers: { 'content-type': '…' }, data: '<response text>' }
```

- Any HTTP status resolves; only network failures reject (code `NETWORK_ERROR`).
- Response header names are lower-cased; `data` is the raw response text.
- GET/HEAD never send a body; POST/PUT/PATCH always send one (empty if none given).

Android only: there is no web or iOS implementation.
