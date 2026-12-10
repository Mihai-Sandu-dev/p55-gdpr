// Staff shell for the mocks (DS-002 navigation, DS-010, DS-011). Provisional until the interview.
// ?role=operator | responsible | admin (default operator) shows that role's navigation and label;
// "Meniu" opens the navigation below 768 px (?menu=open draws it open, for screenshots).
(function () {
  var params = new URLSearchParams(location.search);
  var role = params.get("role") || "operator";
  var names = { operator: "Operator", responsible: "Responsabil", admin: "Administrator" };
  document.addEventListener("DOMContentLoaded", function () {
    document.querySelectorAll("[data-roles]").forEach(function (el) {
      if (el.dataset.roles.split(" ").indexOf(role) < 0) el.hidden = true;
    });
    var label = document.querySelector(".appbar .role");
    if (label) label.textContent = names[role] || names.operator;
    var toggle = document.querySelector(".menu-toggle");
    var nav = document.getElementById("appnav");
    if (!toggle || !nav) return;
    function set(open) { nav.classList.toggle("is-open", open); toggle.setAttribute("aria-expanded", String(open)); }
    toggle.addEventListener("click", function () { set(!nav.classList.contains("is-open")); });
    if (params.get("menu") === "open") set(true);
  });
})();
