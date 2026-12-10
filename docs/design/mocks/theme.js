// Theme toggle (D-013): the device setting by default; a choice on the toggle is
// saved in localStorage and wins. ?theme=light|dark forces one (for screenshots only).
(function () {
  var root = document.documentElement;
  var forced = new URLSearchParams(location.search).get("theme");
  var saved = null;
  try { saved = localStorage.getItem("theme"); } catch (e) { /* storage blocked: follow the device */ }
  var choice = forced || saved;
  if (choice === "light" || choice === "dark") root.dataset.theme = choice;

  function current() {
    if (root.dataset.theme) return root.dataset.theme;
    return matchMedia("(prefers-color-scheme: dark)").matches ? "dark" : "light";
  }
  function label(button) {
    var next = current() === "dark" ? "luminoasă" : "întunecată";
    button.setAttribute("aria-label", "Treceți la tema " + next);
    var text = button.querySelector(".label");
    if (text) text.textContent = "Tema " + next;
  }
  document.addEventListener("DOMContentLoaded", function () {
    document.querySelectorAll("[data-theme-toggle]").forEach(function (button) {
      label(button);
      button.addEventListener("click", function () {
        root.dataset.theme = current() === "dark" ? "light" : "dark";
        try { localStorage.setItem("theme", root.dataset.theme); } catch (e) { /* not saved; still switched */ }
        document.querySelectorAll("[data-theme-toggle]").forEach(label);
      });
    });
  });
})();
