import { n as e } from "./chunk-DiqZc92J.js";
import { at as t, n, o as r, ot as i, r as a, t as o, u as s } from "./icons-DE41TzOR.js";
import { a as c, d as l, i as u, l as d, o as f, r as p, s as m } from "./section-panel-ui-state-B0JKw8gf.js";
import { n as h, r as g } from "./copilot-ui-state-Dc6l_5DA.js";
import { c as _, l as v, o as y, r as b, u as x } from "./copilot-error-handler-BT7DovXD.js";
import { n as S, t as C } from "./copilot-stored-machine-state-ATLj0lwk.js";
import { n as w, r as T } from "./copilot-notification-BLWbuZF1.js";
import { n as E, t as D } from "./base-panel-DzSRwCMM.js";
//#region frontend/copilot/shared/copilot-experimental-features.ts
var O, k, A, j, M, N, P, F, I = e((() => {
	C(), g(), O = (e) => h.userInfo?.copilotExperimentalFeatureFlag === !0 && S.isExperimentalFeatureEnabled(e), k = {
		id: "theme-from-image",
		name: "Theme from Image",
		description: "Generate a custom theme based on an image you provide.",
		enabled: () => O(k),
		available: () => h.appTheme === "lumo",
		requiresReload: !1
	}, A = {
		id: "ai-docs-assistant",
		name: "AI Docs Assistant",
		description: "AI-powered Vaadin documentation assistant.",
		enabled: () => O(A),
		available: () => !0,
		requiresReload: !1
	}, j = {
		id: "testbench-test-recorder",
		name: "TestBench Test Recorder",
		description: "Record user interactions to generate end-to-end Vaadin TestBench tests automatically.",
		enabled: () => O(j),
		available: () => !0,
		requiresReload: !0
	}, M = {
		id: "i18n",
		name: "Internationalization",
		description: "Edit and manage translations for your application.",
		enabled: () => O(M),
		available: () => !0,
		requiresReload: !0
	}, N = {
		id: "annotations",
		name: "Annotations",
		description: "Add and manage comments and annotations on your application views.",
		enabled: () => O(N),
		available: () => !0,
		requiresReload: !0
	}, P = {
		id: "ui-test-generator",
		name: "UI Test Generator",
		description: "Generate Playwright UI Test for your application views.",
		enabled: () => O(P),
		available: () => !0,
		requiresReload: !0
	}, F = [
		k,
		A,
		j,
		M,
		N,
		P
	];
})), L, R, z, B, V;
//#endregion
e((() => {
	y(), a(), m(), I(), w(), i(), C(), g(), _(), n(), u(), E(), f(), L = window.Vaadin.devTools, R = "copilotExperimentalFeatures", z = class extends D {
		constructor(...e) {
			super(...e), this.toggledFeaturesThatAreRequiresServerRestart = [];
		}
		connectedCallback() {
			super.connectedCallback(), this.classList.add("contents");
		}
		render() {
			let e = h.featureFlags.find((e) => e.id === R);
			return s`
      <vaadin-tabsheet class="border-0" theme="no-padding">
        <vaadin-tabs slot="tabs">
          <vaadin-tab id="application-features-tab">Application</vaadin-tab>
          <vaadin-tab id="copilot-features-tab">Copilot</vaadin-tab>
        </vaadin-tabs>
        <div tab="application-features-tab" class="px-4 py-0.5">
          <div class="border-dashed flex flex-col divide-y">
            ${h.featureFlags.filter((e) => e.id !== R).sort((e, t) => e.title.localeCompare(t.title)).map((e) => this.renderFeatureFlag(e))}
          </div>
        </div>
        <div tab="copilot-features-tab" class="px-4 py-0.5">
          <div class="border-dashed flex flex-col divide-y">
            ${e ? this.renderFeatureFlag(e) : r}
            ${this.renderCopilotExperimentalFeatures()}
          </div>
        </div>
      </vaadin-tabsheet>
    `;
		}
		renderFeatureFlag(e) {
			return this.renderFeatureRow({
				id: e.id,
				label: e.title,
				description: s`
        <a
          class="flex gap-0.5 text-xs"
          href="${e.moreInfoLink}"
          id="${e.id}-desc"
          target="_blank"
          rel="noopener noreferrer"
          >More info<vaadin-icon class="icon-sm" .svg="${o.arrowOutward}"></vaadin-icon
        ></a>
      `,
				checked: e.enabled,
				onChange: (t) => this.toggleFeatureFlag(t, e)
			});
		}
		renderCopilotExperimentalFeatures() {
			let e = h.userInfo?.copilotExperimentalFeatureFlag === !0;
			return F.filter((e) => e.available()).sort((e, t) => e.name.localeCompare(t.name)).map((t) => this.renderFeatureRow({
				id: t.id,
				label: t.name,
				description: s`
            <span class="text-xs text-secondary" id="${t.id}-desc"
              >${t.description}</span
            >
          `,
				checked: S.isExperimentalFeatureEnabled(t),
				disabled: !e,
				onChange: (e) => this.toggleExperimentalFeatureFlag(e, t)
			}));
		}
		renderFeatureRow(e) {
			return s`
      <div class="flex gap-2 justify-between py-3.5">
        <div class="flex flex-col ${e.disabled ? "opacity-50" : ""}">
          <label id="${e.id}-label">${e.label}</label>
          ${e.description}
        </div>
        <copilot-toggle-button
          accessible-name-ref="${e.id}-label"
          accessible-desc-ref="${e.id}-desc"
          ?checked=${e.checked}
          ?disabled=${e.disabled ?? !1}
          @on-change=${e.onChange}>
        </copilot-toggle-button>
      </div>
    `;
		}
		toggleFeatureFlag(e, n) {
			let r = e.target.checked;
			this.trackPanelEvent("use-feature", {
				source: "toggle",
				enabled: r,
				id: n.id
			}), L.frontendConnection ? (L.frontendConnection.send("setFeature", {
				featureId: n.id,
				enabled: r
			}), n.requiresServerRestart && h.toggleServerRequiringFeatureFlag(n), T({
				type: t.INFORMATION,
				message: `“${n.title}” ${r ? "enabled" : "disabled"}`,
				details: n.requiresServerRestart ? b() : void 0,
				dismissId: `feature${n.id}${r ? "Enabled" : "Disabled"}`
			}), n.id === R && h.userInfo && h.setUserInfo({
				...h.userInfo,
				copilotExperimentalFeatureFlag: r
			})) : L.log("error", `Unable to toggle feature ${n.title}: No server connection available`);
		}
		toggleExperimentalFeatureFlag(e, t) {
			let n = e.target.checked;
			this.trackPanelEvent("use-experimental-feature", {
				source: "toggle",
				enabled: n,
				id: t.id
			});
			let r = S.isExperimentalFeatureEnabled(t);
			S.setExperimentalFeatureEnabled(t, n), t.requiresReload && n && !r && window.location.reload();
		}
	}, c([d()], z.prototype, "toggledFeaturesThatAreRequiresServerRestart", void 0), z = c([l("copilot-features-panel")], z), B = class extends p {
		constructor(...e) {
			super(...e), this.serverRestarting = !1;
		}
		createRenderRoot() {
			return this;
		}
		render() {
			if (h.serverRestartRequiringToggledFeatureFlags.length === 0 || !x()) return r;
			let e = this.serverRestarting ? "Restarting..." : "Click to restart server";
			return s`
      <vaadin-button
        aria-label="Restart server"
        ?disabled="${this.serverRestarting}"
        theme="icon tertiary"
        @click=${() => {
				this.serverRestarting = !0, v();
			}}>
        <vaadin-icon .svg="${o.refresh}"></vaadin-icon>
        <vaadin-tooltip slot="tooltip" text=${e}></vaadin-tooltip>
      </vaadin-button>
    `;
		}
	}, c([d()], B.prototype, "serverRestarting", void 0), B = c([l("copilot-features-actions")], B), V = {
		header: "Features",
		tag: "copilot-features-panel",
		helpUrl: "https://vaadin.com/docs/latest/flow/configuration/feature-flags",
		actionsTag: "copilot-features-actions",
		toolbarOptions: {
			allowedModesWithOrder: { common: 0 },
			iconKey: "listAlt"
		}
	}, window.Vaadin.copilot.plugins.push({ init(e) {
		e.addPanel(V);
	} });
}))();
export { B as CopilotFeaturesActions, z as CopilotFeaturesPanel };
