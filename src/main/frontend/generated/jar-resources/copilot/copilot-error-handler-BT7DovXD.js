import { n as e } from "./chunk-DiqZc92J.js";
import { O as t, U as n, W as r, at as i, dt as a, g as o, ht as s, j as c, l, n as u, o as d, ot as f, r as p, s as m, t as h, u as g, w as _ } from "./icons-DE41TzOR.js";
import { l as ee, o as v } from "./consts-Bb2hsK2L.js";
import { a as y, i as b, n as x, r as S } from "./copilot-ui-state-Dc6l_5DA.js";
import { i as te, n as ne, r as re, t as ie } from "./directive-SAwEmtVI.js";
import { n as C, t as w } from "./copilot-stored-machine-state-ATLj0lwk.js";
import { n as T } from "./copilot-notification-BLWbuZF1.js";
import { n as E } from "./early-project-state-DGbS9w5W.js";
//#region node_modules/lit-html/directives/unsafe-html.js
var D, O, k = e((() => {
	l(), re(), D = class extends ne {
		constructor(e) {
			if (super(e), this.it = d, e.type !== te.CHILD) throw Error(this.constructor.directiveName + "() can only be used in child bindings");
		}
		render(e) {
			if (e === d || e == null) return this._t = void 0, this.it = e;
			if (e === m) return e;
			if (typeof e != "string") throw Error(this.constructor.directiveName + "() called with a non-string value");
			if (e === this.it) return this._t;
			this.it = e;
			let t = [e];
			return t.raw = t, this._t = {
				_$litType$: this.constructor.resultType,
				strings: t,
				values: []
			};
		}
	}, D.directiveName = "unsafeHTML", D.resultType = 1, O = ie(D);
})), A = e((() => {
	k();
}));
//#endregion
//#region frontend/copilot/shared/copilot-userinfo-util.ts
function ae() {
	let e = x.userInfo;
	return !e || e.copilotProjectCannotLeaveLocalhost ? !1 : C.isSendErrorReportsAllowed();
}
var oe = e((() => {
	o(), S(), $(), w(), t(), T(), f();
}));
//#endregion
//#region frontend/copilot/shared/hotswap-utils.ts
function j() {
	return x.idePluginState?.supportedActions?.find((e) => e === "restartApplication");
}
function M() {
	r(`${v}plugin-restart-application`, {}, () => {}).catch((e) => {
		I("Error restarting server", e);
	});
}
var N = e((() => {
	n(), ee(), $(), y(), T(), f(), S(), E();
}));
//#endregion
//#region frontend/copilot/shared/copilot-error-handler.ts
function P(e) {
	if (e === void 0) return !1;
	let t = Object.keys(e);
	return t.length === 1 && t.includes("message") || t.length >= 3 && t.includes("message") && t.includes("exceptionMessage") && t.includes("exceptionStacktrace");
}
function se() {
	let e = "A server restart is required";
	return j() ? _(g`${e}${F()}`) : _(g`${e}`);
}
function F() {
	return j() ? g`<vaadin-button
      class="mt-2"
      theme="primary"
      @click=${(e) => {
		let t = e.target;
		t.disabled = !0, t.innerText = "Restarting...", M();
	}}>
      Restart Now
    </vaadin-button>` : d;
}
function I(e, t) {
	let n = t;
	if (n && Y(n)) {
		X(n);
		return;
	}
	let r = P(t) ? t.exceptionMessage ?? t.message : t, a = {
		type: i.ERROR,
		message: "Copilot internal error",
		details: e + (r ? `\n${r}` : "")
	};
	P(t) && t.suggestRestart && j() && (a.details = _(g`${e}<br />${r} ${F()}`), a.delay = 3e4), c(a);
	let o;
	o = t instanceof Error ? t.stack : P(t) ? t?.exceptionStacktrace?.join("\n") : t?.toString(), b.emit("system-info-with-callback", {
		callback: (t) => b.send("copilot-error", {
			message: `Copilot internal error: ${e}`,
			details: o,
			versions: t
		}),
		notify: !1
	});
}
function L(e) {
	return e?.stack?.includes("cdn.vaadin.com/copilot") || e?.stack?.includes("/copilot/copilot/") || e?.stack?.includes("/copilot/copilot-private/");
}
function R() {
	let e = window.onerror;
	window.onerror = (t, n, r, i, a) => {
		if (L(a)) {
			I(t.toString(), a);
			return;
		}
		e && e(t, n, r, i, a);
	}, s((e) => {
		L(e) && I("", e);
	});
	let t = window.Vaadin.ConsoleErrors;
	if (Array.isArray(t)) for (let e of t) Array.isArray(e) ? Q.push(...e) : Q.push(e);
	B((e) => Q.push(e));
}
function z(e, t, n, r, i, a) {
	let o = { ...e }, s = window.Vaadin.copilot.tree, c = window.Vaadin.copilot.customComponentHandler;
	o.nodes.forEach((e) => {
		e.node = s.allNodesFlat.find((t) => {
			if (!t.isFlowComponent) return !1;
			let n = t.node;
			return n.uiId === e.uiId && n.nodeId === e.nodeId;
		});
	});
	let l = [];
	n && l.push(`Error Message -> ${n}`), r && l.push(`Error Details -> ${r}`), l.push(`Active Level -> ${c.getActiveDrillDownContext() ? c.getActiveDrillDownContext()?.nameAndIdentifier : "No active level"}`), o.nodes.length > 0 && (l.push("\nRelevant Nodes:"), o.nodes.forEach((e) => {
		l.push(`${e.relevance} -> ${e.node?.nameAndIdentifier ?? "Node not found"}`);
	})), o.relevantPairs.length > 0 && (l.push("\nAdditional Info:"), o.relevantPairs.forEach((e) => {
		l.push(`${e.relevance} -> ${e.value}`);
	})), a && (l.push("Versions"), l.push(a));
	let u = {
		name: "Info",
		content: l.join("\n")
	};
	o.items.unshift(u), i && o.items.push({
		name: "Stacktrace",
		content: i
	}), b.emit("system-info-with-callback", {
		callback: (e) => {
			o.items.push({
				name: "Versions",
				content: e
			}), t(o);
		},
		notify: !1
	});
}
function B(e) {
	let t = window.Vaadin.ConsoleErrors;
	window.Vaadin.ConsoleErrors = { push: (n) => {
		n[0] === null || n[0] === void 0 || (n[0].type !== void 0 && n[0].message !== void 0 ? e({
			type: n[0].type,
			message: n[0].message,
			internal: !!n[0].internal,
			details: n[0].details,
			link: n[0].link
		}) : e({
			type: i.ERROR,
			message: n.map((e) => V(e)).join(" "),
			internal: !1
		}), t.push(n));
	} };
}
function V(e) {
	return e.message ? e.message.toString() : e.toString();
}
var H, U, W, G, K, q, J, Y, X, Z, Q, $ = e((() => {
	p(), A(), a(), y(), S(), oe(), N(), t(), f(), u(), H = (e, t) => e.error ? (Z(e.error, t), !0) : !1, U = (e, t, n) => {
		c({
			type: i.ERROR,
			message: e,
			details: _(g`${W(t)} ${K(n)}`),
			delay: 3e4
		});
	}, W = (e) => e.length === 0 ? d : e.length < 80 ? G(e) : g`<vaadin-details class="flex flex-col peer w-full" theme="no-padding reverse">
    <vaadin-details-summary class="font-medium -ms-3 self-start text-secondary text-xs" slot="summary"
      >Details</vaadin-details-summary
    >
    ${G(e)}
  </vaadin-details>`, G = (e) => g`<code class="codeblock"
    >${O(e)}<copilot-copy class="absolute end-0 flex top-0"></copilot-copy
  ></code>`, K = (e) => e ? g`
    <vaadin-button
      class="peer-has-[[opened]]:mt-2"
      @click="${() => {
		e && b.emit("submit-exception-report-clicked", e);
	}}"
      id="report-issue">
      <vaadin-icon slot="prefix" .svg="${h.bugReport}"></vaadin-icon>
      Report Issue</vaadin-button
    >
  ` : d, q = (e, t, n, r, i) => {
		i ? z(i, (n) => {
			U(e, t, n);
		}, e, t, n) : U(e, t), ae() && (r?.templateData && typeof r.templateData == "string" && r.templateData.startsWith("data") && (r.templateData = "<IMAGE_DATA>"), b.emit("system-info-with-callback", {
			callback: (t) => b.send("copilot-error", {
				message: e,
				details: String(n).replace("	", "\n") + (r ? `\n \nRequest: \n${JSON.stringify(r)}\n` : ""),
				versions: t
			}),
			notify: !1
		})), x.clearOperationWaitsHmrUpdate();
	}, J = ["unsupported-source-language", "mixed-language-not-supported"], Y = (e) => !!e?.code && J.includes(e.code), X = (e) => {
		c({
			type: i.WARNING,
			message: e.exceptionMessage?.trim() || e.message
		}), x.clearOperationWaitsHmrUpdate();
	}, Z = (e, t) => {
		if (Y(e)) {
			X(e);
			return;
		}
		q(e.message, e.exceptionMessage ?? "", e.exceptionStacktrace?.join("\n") ?? "", t, e.exceptionReport);
	}, Q = [];
}));
//#endregion
export { H as a, N as c, A as d, O as f, I as i, M as l, Q as n, $ as o, se as r, R as s, B as t, j as u };
