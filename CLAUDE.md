# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project state

Sample (publishing) screens under `views/sample` plus the shared JS/CSS standards. No domain code, login or persistence yet; the libraries for them (Security + OAuth2 client, Entra ID, MyBatis, Jasypt) are wired but not configured. Base package: `com.operation.hub`.

## Stack

- Java 17, Maven (use the wrapper: `./mvnw` in Bash, `.\mvnw.cmd` in PowerShell)
- Spring Boot **4.1.2**. Boot 4 uses split, module-specific starters (`spring-boot-starter-webmvc`, `spring-boot-starter-webmvc-test`, `spring-boot-starter-security-test`). Don't assume Boot 2/3 starter names, package locations, or auto-config classes. Check the Boot 4 docs when unsure.
- Spring Security is on the classpath through `spring-boot-starter-security-oauth2-client` (the Boot 4 name of `spring-boot-starter-oauth2-client`). `config/SecurityConfig` currently permits every URL so the sample screens open without login; CSRF protection stays on (`include/head.jsp` renders the `_csrf` meta tags that `siemens.fetch` sends). Configure protected URLs and `oauth2Login` there when login is added. `spring-security-taglibs` is still commented out, and the sample login screen and top bar use no `sec:` tags.
  - Session expiry: the timeout is `server.servlet.session.timeout` (30m). `config/security/SessionExpiredHandler` (registered in `SecurityConfig` as entry point and access-denied handler) redirects a page request to `SecurityConfig.LOGIN_URL` but answers an ajax request (header `x-ajax-call: true` or `X-Requested-With`, both sent by `siemens.fetch`) with **401** JSON; an ajax POST whose CSRF token vanished with the session also gets 401 instead of 403. `siemens.js` turns 401 into the session-expired alert and goes to `siemens.config.loginUrl`, which must equal `LOGIN_URL`. It only takes effect once URLs are protected (everything is `permitAll` for now).
- Microsoft Entra ID (Azure AD) login: `spring-cloud-azure-starter-active-directory` (version from the `spring-cloud-azure-dependencies` BOM, 7.x = Spring Boot 4). It replaces CS Webtool's `azure-spring-boot-starter-active-directory`, which ended at 4.0.0 for Boot 2. Inactive until `spring.cloud.azure.active-directory.enabled=true` and the tenant/client values are set.
- MyBatis: `mybatis-spring-boot-starter` 4.1.x with the MySQL driver (`mysql-connector-j`, same DB as CS Webtool) on Boot's default HikariCP pool. Mapper interfaces get `@Mapper` (no `@MapperScan`), mapper XML goes in `src/main/resources/mybatis/mapper/<group>/`, and classes in any `com.operation.hub.**.model` package are type aliases. `spring.datasource.*` in `application.yaml` reads `DB_HOST` / `DB_PORT` / `DB_NAME` / `DB_USERNAME` / `DB_PASSWORD` from the environment and falls back to a local DB (`localhost:3306/operation_hub`, `root`, empty password); never commit real credentials (environment variable or `ENC(...)`). The connection is opened on the first query, so the app and the tests start without a DB.
- Jasypt: `jasypt-spring-boot-starter` 4.0.4 decrypts `ENC(...)` values in `application.yaml` (verified on Boot 4.1.2 although it is built against Boot 3.5). The key is never committed: pass `JASYPT_ENCRYPTOR_PASSWORD` or `--jasypt.encryptor.password=`.
- Device check: a controller method takes a `Device` argument (`config/device`, enum `PC` / `MOBILE` / `TABLET` with `isMobile()` / `isTablet()`), resolved from the request User-Agent by `DeviceArgumentResolver` (registered in `config/WebMvcConfig`). It replaces CS Webtool's spring-mobile `Device`, which does not run on Boot 4. Use it only to branch screens, never for permissions; iPadOS Safari reports itself as a Mac and counts as PC.
- XSS input filter (`config/xss`, written in-house because CS Webtool's lucy-xss-servlet is `javax`-only): every request value has `& < > " '` replaced with HTML entities before it reaches a controller. `XssEscapeFilter` covers query/form/multipart parameters (exclude URLs with `siemens.xss.exclude-paths`, Ant patterns); `XssStringDeserializer` covers `@RequestBody` JSON and is attached only to the MVC request converter in `XssConfig`. **Stored values are therefore already escaped**: use `XssEscaper.unescape()` when writing them to Excel, mail or another system. Output escaping (`<c:out>`, `siemens.util.escapeHtml`, DataTables) is still applied, so a stored `&lt;` shows up literally as `&lt;` on screen; that is the known cost of input filtering.
- Lombok is wired as an annotation processor in `maven-compiler-plugin` for both main and test compilation.
- Common libraries in `pom.xml`: `spring-boot-starter-validation` (Bean Validation), `spring-boot-starter-mail` (Jakarta Mail, `jakarta.mail.*`), Apache POI `poi-ooxml` (Excel; version in the `poi.version` property, not managed by Boot).
- Packaged as a **WAR** (required for JSP; JSP files live in `src/main/webapp/WEB-INF/views`, JSTL + Jasper in `pom.xml`): `ServletInitializer` supports deployment to an external servlet container, and `spring-boot-starter-tomcat` is `provided`. The built WAR still runs standalone with `java -jar`.

## Commands

```bash
./mvnw spring-boot:run                 # run locally on http://localhost:8090 (`server.port`; DevTools enabled for auto-restart)
./mvnw clean package                   # build WAR into target/
./mvnw test                            # run all tests
./mvnw test -Dtest=DeviceTest             # single test class
```

No linter or formatter is configured.

## Frontend (JSP + Bootstrap 5)

- **Design target: CS Webtool**, the sibling project `../gb-siemens` (JSP + Bootstrap 3 + Gentelella). `static/assets/css/style.css` was tuned so rendered sizes, colors and fonts match CS Webtool, measured element by element in a headless browser.
  - Class names match it: `left_col`, `top_nav`, `right_col`, `page-title`, `x_panel`/`x_content`, `jambo_table`, `user-profile`, `si-*` icons.
  - When changing styles, compare against CS Webtool instead of falling back to Bootstrap 5 defaults.
  - Don't copy gb-siemens's `style.css` or Bootstrap 3 markup (`col-xs-*`, `pull-right`, `panel`, jQuery plugins) back in.
- Key values taken from CS Webtool:
  - Body: 13px, line-height 1.471, color `#333`, letter-spacing -0.3px. Links `#5a738e`.
  - Inputs: 14px, 34px tall, border `#ccc`, no rounded corners.
  - Buttons: 14px, 34px tall, 3px corners (sm 30px, lg 46px). `.btn-default` is the Bootstrap 3 white button.
  - Search labels: bold.
  - Radios and checkboxes: the iCheck `green.png` sprite applied to `.form-check-input`.
  - Top bar: 73px. Table cells: 8px padding, light-grey header.
  - Modal: Bootstrap 3 look (white header, footer buttons centered).
  - Validation: only invalid fields are marked (red), with no green check on valid ones.
- Theme mechanics: colors and sizes are CSS variables on `:root` (`--siemens-*`). Bootstrap is themed by overriding its `--bs-*` and component variables there, not with Sass.
- Font: same stack as CS Webtool (`--siemens-font-family`: "Helvetica Neue", Roboto, Arial, "Droid Sans", sans-serif).
  - English and digits render in Arial; Korean renders in the PC's system font. CS Webtool declares a Noto web font but a later Gentelella `body` rule overrides it.
  - The `Noto Sans CJK KR Web` files in `static/assets/font/` are declared but unused, as in CS Webtool.
  - To force one Korean font everywhere, add that name to `--siemens-font-family`. The files only cover the 2,350 common Hangul syllables (KS X 1001); rarer ones and symbols like ①※㈜ fall back to the system font.
- Vendored libraries (static files, no CDN/WebJars), under `static/assets/vendor/<lib>-<version>/`:
  - Bootstrap **5.3.8** and Bootstrap Icons **1.13.2**.
  - FullCalendar **7.1.3** (MIT, vanilla; the global bundle works without native Temporal).
    - Use `assets/js/siemens-calendar.js` → `siemens.calendar(el, opts)`, loaded on every page by `include/head.jsp` together with the FullCalendar files; it applies Korean, the CS Webtool toolbar, and the `#CALENDAR` colours.
    - Its resource timeline is a paid premium feature. The Real-time 모니터링 timeline is plain HTML/CSS instead.
  - Handsontable **6.2.2**: the same version CS Webtool uses, and the last MIT release. 7.0+ needs a commercial licence, so do not upgrade.
    - Use `assets/js/siemens-handsontable.js` → `siemens.grid(el, opts)`. It and the Handsontable files are loaded on every page by `include/head.jsp`; the vendor paths live only there.
    - Defaults are set once: centred cells, 23px rows, `stretchH: 'none'`, width taken from the wrapping `.table-responsive`. Do not repeat `className: 'htCenter htMiddle'`, `rowHeights` or `width` per screen.
    - Read-only cells get red text. A `cells` callback can return `className: '... hot-empty-row'` for a yellow row (see `sample/adm/cse-list.jsp`).
    - Only for spreadsheet-style editing screens. Ordinary lists use DataTables.
  - vis-timeline **8.5.4** (Apache-2.0 OR MIT) and EventCalendar **5.18.1** (`@event-calendar/build`, MIT): only for the Real-time Monitor comparison pages (`sample/egn/real-plain.jsp`, `real-vis.jsp`, `real-ec.jsp`, shared head `_real-head.jsp`, data `GET /sample/egn/real/data` polled with `siemens.fetch`). Remove the ones not chosen once the approach is decided.
  - To upgrade, replace the folder and update the paths that reference it (`grep -r vendor/<lib>` in `src/main/webapp/WEB-INF/`).
- No jQuery. `static/assets/js/common.js` holds only the layout logic: sidebar toggle, active menu and `.table-freeze` header offsets.
- **Common functions: `static/assets/js/siemens.js` → `window.siemens`.** This is the project standard; it replaces gb-siemens's jQuery `siemens.js` (`siemens.ajax`, `modal_show`, `handleError`, `siemens.excel` / `util` / `valid`). `include/head.jsp` loads it on every page. Do not call the native `fetch()`, `alert` or `confirm` directly in screens (server calls go through `siemens.fetch`, formerly `siemens.ajax`), and add new shared helpers here instead of per page.
  - **Only what the current screens use is kept (unused helpers were removed on 2026-11-28).** Not present yet, add when a screen first needs it: urlencoded POST / multipart calls (`siemens.ajax.post`, `multipart`), 400 field-error marking, `siemens.excel`, `siemens.valid`, `siemens.util` `isNull` / `nvl` / `day` / `time` / `mergeRow`, the date picker (`siemens.util.picker`) and `siemens.realtime.open`. gb-siemens's `siemens.js` is the reference for their behaviour.
  - Server calls: `siemens.fetch.get(url, data)` and `siemens.fetch.postJson(url, data)` (`application/json` body for `@RequestBody`; `data` is an object, a form or a `FormData`, and a form is converted with `siemens.form.toJson`). Options go in a trailing object: `loading` (default true), `timeout` (30s), `handleError`, `headers`. The internal function is named `fetch(options)` and shadows the browser one, so inside `siemens.js` the native call is written `window.fetch`. It also sends non-GET methods as urlencoded (used by `siemens.modal.open` with `method: 'POST'`).
    - HTTP 2xx resolves with the response body as is. Business success/failure (`result: 'Y'/'N'`, as in gb-siemens's `ResponseData`) is checked by the screen.
    - HTTP errors, network errors and timeouts show a common `siemens.alert` and reject with a `FetchError` (`type`, `status`, `data`). Screens need no `.catch`. Pass `handleError: false` to handle it in the screen.
    - 401 → session-expired alert, then `siemens.config.loginUrl`. 403 → no permission. This follows the HTTP standard, the reverse of gb-siemens, so the server side must send 401 for an expired session.
    - Every call sends `X-Requested-With`, `x-ajax-call: true`, and the CSRF header if the meta tags exist.
  - `siemens.url(path)` prepends the context path (from `<meta name="context-path">` in `include/head.jsp`); `siemens.fetch` URLs go through it automatically.
  - `siemens.modal.open(url, params, {method})` loads a server-rendered `.modal` fragment into `#modal_area`, runs `<script>`s inside it, shows it, and removes it on close. By default it closes the modals already open; `{ multiple: true }` stacks the new one on top instead (z-index is raised per level, also for `siemens.alert` / `confirm` over a modal). A fragment opened twice has duplicate ids, so its script should look inside its own modal element. It is async: code that needs the modal goes in `.then(el => ...)` or inside the fragment. `siemens.modal.close()` closes the top one (`close(el)` a given one), `siemens.modal.closeAll()` all of them.
  - Any element with `data-modal-url="/path"` opens that modal fragment on click (the sidebar's My Account → `sample/com/_account-modal.jsp`).
  - `siemens.alert(msg)` (Promise), `siemens.confirm(msg, {okText})` (Promise<boolean>), `siemens.toast(msg, type)`, `siemens.loading.show()` / `.hide()` (counted, so overlapping calls are safe).
  - `siemens.form.toObject(form)` (flat, for query parameters), `.toJson(form)` (object for a JSON body: `user.name` and `items[0].code` become nested objects/arrays, repeated names and `tags[]` become arrays, files are skipped), `.validate(form)` (browser validation + `was-validated`, returns boolean), `.enable(fields, on)` (disables and clears a field or a list of fields), `.matches(form, row, names)` (list-filter comparison: each named input is empty or equals `row[name]`), `.onEnter(input, fn)`.
  - `siemens.storage.set(key, value)` / `.get(key, defaultValue)` / `.remove(key)` / `.has(key)`: browser storage with JSON values (objects, arrays, numbers round-trip). `localStorage` by default, `{ session: true }` as the last argument for `sessionStorage`. It never throws when storage is unavailable (`set` / `remove` return `false`, `get` returns the default). Use it instead of calling `localStorage` directly in screens; no passwords, tokens or personal data.
  - `siemens.dateNav(root, { format, onChange })`: the ◀ date ▶ navigator (`.ts-date-nav` with `data-nav="prev"` / `"next"` buttons and an `input[type=date|month]` inside the label). Steps by day or month from the input type; returns `{ input, value(), set(v), move(n) }`.
  - `siemens.util`: `formatDate`, `today`, `parseDate` (`yyyy-MM-dd` / `yyyyMMdd` / `yyyy-MM` → local `Date`; use it instead of `new Date(str)`), `options(list, selected, {blank})` (escaped `<option>` HTML; `blank` is `true` or the label of the empty first option), `comma`, `escapeHtml` (use it for any server value put into `innerHTML`), `debounce`.
  - Naming: everything project-specific uses the `siemens` prefix: the JS namespace, CSS variables (`--siemens-*`), CSS classes (`.siemens-loading`, `.siemens-grid`, `.siemens-calendar`, `.siemens-row`, `.siemens-col` ...) and helper files (`siemens-calendar.js`, `siemens-handsontable.js`, `siemens-datatables.js`). The former `oh-` prefix is gone; do not reintroduce it.
- **List tables use DataTables** (vendored `datatables-3.1.4`, loaded on every page by `include/head.jsp`) through the common function in `assets/js/siemens-datatables.js`. Each page JSP calls it in its own `<script>`; there is no attribute-based auto-init.
  - **The JSP holds only an empty `<table class="table table-striped jambo_table" id="tableList"></table>`.** The header (`thead`) is built from `columns` in script and the rows are loaded asynchronously from a JSON endpoint; do not write `thead`/`tbody` in the JSP. Only a total row (`tfoot`) stays in the JSP.
  - A page declares just the URL, the search form and the columns; everything else (Korean messages, paging, look, escaping, writing edited values back) is in the common file:
    ```js
    const table = siemens.dataTable('#tableList', {
        url: '/adm/user/list',          // JSON array (or { data: [...] }), fetched with siemens.fetch.get
        form: '#searchForm',            // its values are the query; submit reloads the list without a page reload
        columns: [['pernr', '사번'], ['email', 'Email', { className: 'a-left' }], ['status', '상태', { select: ['On', 'Hold'] }]]
    });
    table.reload();                     // after a save
    ```
  - Columns are `['key', 'Title', { options }]` (a DataTables column object also works). Column options: `number: true` (thousands separator), `ellipsis: true`, `select: [list]` (+ `blank: true | '선택'`), `input: true | { readonly, placeholder, title }`, `inputClass`, `disabled: true | function (row)`, `filter` (Excel-style ▼ value menu), `className`, or a custom `render(value, type, row)` (escape with `siemens.util.escapeHtml`). Values of columns without `render` are HTML-escaped automatically. Titles are HTML.
  - Table options, only when needed: `params` (object or function, instead of `form`), `count: '#listCount'` (filtered row count), `scroll: 560` (fixed-height scrolling list without paging), `empty: '...'` (no-rows message), `filter: true` (column filter on every column, only where the design shows it), `header: [[{ title, colspan, rowspan }], ...]` (multi-row header), `onLoad(rows, table)`, `onEdit(row, key, value)` (an in-cell `select`/`input` changed; the row data is already updated, so the page only saves), `onRowClick(row)`. Plain DataTables options still pass through (`paging: false`, `ordering: true`, `createdRow`). Column sorting is off by default.
  - Client-side filtering of an already loaded list: `table.bindFilter(form, (rowData, els) => boolean, { reset: '#btnReset' })` or `table.search.fixed(name, fn)` + `table.draw()`. `table.clearColumnFilters()` resets the column filters.
  - When the columns change per search (`egn/daily.jsp`), call `siemens.dataTable` again on the same table; the previous instance is cleaned up automatically.
  - Sample list data: `SampleDataController` serves `GET /sample/data/{name}` from `src/main/resources/sample/data/{name}.json` (the home page list is `home.json`; add a row there for a new sample screen). Real screens return the list from their own controller.
  - DataTables cannot handle merged cells (`rowspan`/`colspan`) in `tbody`: those tables stay plain (`egn/weekly.jsp`, `service-car/manage.jsp`).
  - Spreadsheet-style editing screens use Handsontable.
- JavaScript (files under `assets/js` and inline JSP scripts) is indented with 4 spaces.
- **Every script runs in strict mode.** Each JS file and each inline `<script>` is one IIFE whose first statement is `'use strict';` (`(function () { 'use strict'; ... })();`), including one-line scripts. Anything other scripts need is assigned explicitly to `window.siemens` (or `window.<name>` for a screen piece); no implicit globals.
- **No `var`.** Declare with `const`, and with `let` only when the variable is reassigned.
- **JS comments are `//` only**, also for multi-line and function-header comments; no `/* */` or `/** */` blocks (JSP comments stay `<%-- --%>`, Java keeps Javadoc).
- **Shared functions are written `siemens.name = function (args) { ... };`**, and a group as one object whose members are `name: function (args) { ... }` (`siemens.fetch = { get: function (url, data, options) { ... }, ... }`). No method shorthand (`get(url) {}`) or arrow function for a public member; arrows are for callbacks and small internal helpers. Each helper file starts with `const siemens = window.siemens = window.siemens || {};` and uses `siemens.` after that.
- Shared screen pieces: `sample/com/_equip-search.jsp` (equipment search by Functional Location / Serial No, used by SK Request and RUH Triggering via `equipSearch(id)`); request screens share `assets/css/cswt/request.css`. The `#REFRESH` section at the end of `style.css` is the cleaner look (rounded panels, inputs, buttons, paging; list tables keep the CS Webtool look) layered over the CS Webtool values; edit it there rather than the sections above.
- **JSP gotchas:** EL is evaluated inside `<script>` too, so a JS template literal `${x}` must be written `\${x}` (or use string concatenation). HTML comments are also processed, so put `${...}`, or `<c:...>` examples in `<%-- --%>` comments. Escape every dynamic value with `<c:out value="${x}"/>` (`${x}` alone is not escaped). Use `<c:url value='/path'/>` for links; pages declare `session="false"` so no `;jsessionid` is appended. `?error` (empty value) is `${not empty paramValues.error}`, not `param.error`.
- Layout: **no custom tags (no `WEB-INF/tags`, no tag files).** Every page is a full HTML document that pulls in the shared pieces with plain includes: `<%@ include file="/WEB-INF/views/include/head.jsp" %>` and its own `<title>` in `<head>` (page-specific CSS `<link>`s after it), then `<jsp:include>` of `include/sidebar.jsp` and `include/topnav.jsp`, the content in `<main class="right_col" role="main">`, and the page `<script>` before `</body>`. **`include/head.jsp` holds every shared import, CSS and JS** (Bootstrap, icons, DataTables, Handsontable, FullCalendar, `style.css`, `common.js`, `siemens*.js`); there is no `scripts.jsp` / `grid-head.jsp` / `grid-scripts.jsp`. The scripts are in `<head>` without `defer` / `async` so page scripts can use `siemens` right away, which means a shared script must not touch `document.body` at load time (use `DOMContentLoaded`). A page adds only its own CSS (`assets/css/cswt/*.css`) and a library no other screen uses. `views/sample/home.jsp` is the minimal example. The login page has no sidebar or top bar.
  - Reused partial markup is a `_name.jsp` fragment next to the pages that the page `<jsp:include>`s (for example `sample/adm/_pmts-modal.jsp`); a piece a controller returns on its own is a separate view.
  - The sidebar menu lives in `WEB-INF/views/include/sidebar.jsp`. `common.js` marks the active item by matching `location.pathname` against link `href`s, so add menu links there with `<c:url>`.
- Page-only CSS goes in `static/assets/css/cswt/<group>.css`. Shared CS Webtool patterns are in the `#CSWT COMMON` section of `style.css`, for example:
  - text and notices: `.guide-text`, `.alert-line`
  - colours: `.legend`, the `bg-*` team/type colours, `.cell-warning`, `.cell-delay`, `.row-total`
  - modals and output: `.scroll-box`, `.upload-result`, `.form-static`, `.well`, `.ln_solid`
  - Bootstrap 5's own `bg-warning` clashes with CS Webtool's, so warning cells use `cell-*`.
- Form controls share fixed heights set by `--siemens-input-height` (34px, plus `-sm` 30px) so inputs, selects, date fields and `input-group-text` line up. Use `form-control-sm` and the like instead of per-page height or padding overrides. Only what screens use is styled: there is no theme CSS yet for `-lg` inputs, `form-switch`, `is-valid`, or the DataTables search box / page-length select / column sorting, so add it together with the first screen that needs one.
- JSP edits under `src/main/webapp` show up in a running `spring-boot:run` immediately; static files under `src/main/resources` still need to be copied to `target/classes` (an IDE build or `./mvnw resources:resources`).
