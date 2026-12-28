/**
 * Topic 23, every common web control: one small browser test per control, each on a public
 * practice page (the-internet.herokuapp.com, Selenium's own test pages on selenium.dev, jQuery UI's
 * demos, LetCode) with a local copy in src/test/resources/site for {@code -Dpractice.site=local}.
 *
 * <p>Text fields and buttons, drop-downs (single, multi and custom), check boxes, radio buttons
 * and text areas, alerts and modals, frames and iframes, windows and tabs, shadow DOM, mouse
 * actions, a slider, the keyboard, scrolling, file upload and download, a date picker, static and
 * paginated tables, elements that come and go, basic authentication, cookies and storage, links and
 * broken images, screenshots, tooltips and geolocation. The login form and waiting for content are
 * in topic 17.
 *
 * <p>Added Dec 2026 (coverage round). Every test uses the {@code @BrowserTest} extension from
 * topic 17, so it gets a fresh browser and a screenshot when it fails.
 */
package io.github.logeshlodi.junit5.lesson23_web_controls;
