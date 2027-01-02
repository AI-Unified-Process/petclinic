import { n as e } from "./chunk-DiqZc92J.js";
import { U as t, W as n, at as r, dt as i, g as a, gt as o, n as s, o as c, ot as l, r as u, t as d, u as f, v as p } from "./icons-DE41TzOR.js";
import { l as m, o as h } from "./consts-Bb2hsK2L.js";
import { a as g, d as _, i as v, l as y, o as b, r as x, s as S } from "./section-panel-ui-state-B0JKw8gf.js";
import { n as C, r as w } from "./copilot-ui-state-Dc6l_5DA.js";
import { a as T, c as E, i as D, l as O, o as k, u as A } from "./copilot-error-handler-BT7DovXD.js";
import { n as j, t as M } from "./copilot-stored-machine-state-ATLj0lwk.js";
import { n as N, r as P } from "./copilot-notification-BLWbuZF1.js";
import { n as F, t as I } from "./base-panel-DzSRwCMM.js";
import { n as L, t as R } from "./copilot-message-box-BFYRr4_l.js";
//#region frontend/copilot/plugins/copilot-vaadin-versions/vaadin-version-request.ts
function z() {
	C.setVaadinVersionState({ loading: !0 }), n(`${h}get-new-vaadin-versions`, { includePreReleases: j.getNewVersionPreReleasesVisible() }, (e) => {
		let t = e.data;
		if (t.error) {
			C.setVaadinVersionState({
				loading: !1,
				errorMessage: t.error.message,
				hasError: !0,
				versions: []
			});
			return;
		}
		if (!t.newVersions) return;
		let n = JSON.parse(t.newVersions);
		C.setVaadinVersionState({
			versions: n,
			loading: !1,
			hasError: !1
		});
	});
}
var B = e((() => {
	t(), m(), M(), w(), i(), o(() => j.getNewVersionPreReleasesVisible(), () => {
		z();
	}, { fireImmediately: !0 });
})), V, H, U;
//#endregion
e((() => {
	S(), l(), u(), F(), w(), v(), s(), M(), t(), m(), N(), R(), B(), k(), E(), a(), b(), V = class extends I {
		constructor(...e) {
			super(...e), this.renderIcon = (e) => e.name === "Flow" ? d.flow : e.name === "Hilla" ? d.hilla : e.name === "Web Components" || e.name === "Flow Components" ? d.uiComponents : e.name === "TestBench" ? d.checklist : e.name.indexOf("MPR") === -1 ? e.name.indexOf("AppSec") === -1 ? e.name.indexOf("Collaboration") === -1 ? e.name === "Copilot" || e.name === "CoPilot" ? d.copilot : e.name.indexOf("Kubernetes") === -1 ? e.name.indexOf("Observability") === -1 ? e.name.indexOf("SSO") === -1 ? e.name.indexOf("Modernization") === -1 ? d.code : d.rocketLaunch : d.login : d.visibility : d.kubernetes : d.group : d.verifiedUser : d.playCircle;
		}
		render() {
			return f`
      <ul class="list-none m-0 pb-2.5 px-2">
        ${this.renderContent()}
      </ul>
    `;
		}
		renderContent() {
			return C.newVaadinVersionState === void 0 || C.newVaadinVersionState.loading ? L("loading", "Versions are loading...") : C.newVaadinVersionState.hasError ? L("error", C.newVaadinVersionState.errorMessage ?? "Unable to display new versions") : !C.newVaadinVersionState.versions || C.newVaadinVersionState.versions.length === 0 ? L("success", "Vaadin version is up to date") : f`
      ${C.newVaadinVersionState.versions.map((e, t) => this.renderNewVersionItem(e, t === 0))}
    `;
		}
		renderNewVersionItem(e, t) {
			return f`
      <li>
        <vaadin-details ?opened="${t}">
          <vaadin-details-summary class="relative" slot="summary">
            <div class="flex gap-2 items-center">
              ${e.version}
              ${t ? f`<span
                    class="bg-blue-3 dark:bg-blue-7 font-normal inline-flex px-1.5 py-px rounded-full text-xs text-blue-11 dark:text-blue-12"
                    >Latest</span
                  >` : c}
              <vaadin-button
                aria-label="Update"
                class="absolute end-0 top-0"
                theme="icon tertiary"
                ?disabled="${this.updateClickedVersion !== void 0}"
                @click="${(t) => {
				t.stopPropagation(), this.sendUpdateRequest(e.version, e.preRelease);
			}}">
                <vaadin-icon
                  class="${this.updateClickedVersion === e.version ? "animate-spin" : ""}"
                  .svg="${this.updateClickedVersion === e.version ? d.progressActivity : d.upgrade}"></vaadin-icon>
                <vaadin-tooltip slot="tooltip" text="Update"></vaadin-tooltip>
              </vaadin-button>
            </div>
          </vaadin-details-summary>
          <ul class="border-dashed divide-y list-none m-0 pe-2 ps-8">
            ${e.changelogs.map((e) => f`
                <li class="flex gap-2 py-2">
                  <vaadin-icon .svg="${this.renderIcon(e)}"></vaadin-icon>
                  ${e.name}
                  <a href="${e.url}" target="_blank">${e.version}</a>
                </li>
              `)}
          </ul>
        </vaadin-details>
      </li>
    `;
		}
		sendUpdateRequest(e, t) {
			p("use-vaadin-versions", {
				source: "updateVersion",
				preRelease: t
			}), this.updateClickedVersion = e;
			let i = {
				newVersion: e,
				preRelease: t
			};
			n(`${h}update-vaadin-version`, i, (e) => {
				this.updateClickedVersion = void 0;
				let t = !T(e.data, i);
				if (t) {
					let e = "Please restart the server";
					A() && (e = "Server will be restarted by the IDE plugin", O()), P({
						message: "Version updated",
						type: r.INFORMATION,
						details: e
					});
				}
				return t;
			}).catch((e) => {
				D("Error updating version", e);
			});
		}
	}, g([y()], V.prototype, "updateClickedVersion", void 0), V = g([_("copilot-vaadin-versions")], V), H = class extends x {
		createRenderRoot() {
			return this;
		}
		render() {
			let e = j.getNewVersionPreReleasesVisible();
			return f`<vaadin-button
      aria-pressed="${e}"
      theme="tertiary"
      @click="${(e) => {
				e.stopPropagation(), p("use-vaadin-versions", { source: "togglePrereleases" }), j.setNewVersionPreReleasesVisible(!j.getNewVersionPreReleasesVisible());
			}}">
      <vaadin-icon slot="prefix" .svg="${e ? d.visibility : d.visibilityOff}"></vaadin-icon>
      Prereleases
    </vaadin-button>`;
		}
	}, H = g([_("copilot-vaadin-versions-actions")], H), U = {
		header: "Vaadin Versions",
		tag: "copilot-vaadin-versions",
		actionsTag: "copilot-vaadin-versions-actions"
	}, window.Vaadin.copilot.plugins.push({ init(e) {
		e.addPanel(U);
	} });
}))();
export { V as CopilotVaadinVersions, H as CopilotVersionCheckerActions, U as versionCheckerPanel };
