#!/usr/bin/env bash
# Smoke test against a running gdportal. Usage:
#   ADMIN_EMAIL=... ADMIN_PASSWORD=... scripts/smoke.sh https://gdportal.onrender.com
# The admin credentials come only from the caller's environment, never from the repo.
# The password goes to curl on stdin, so it never appears in argv (ps) or in output.
# Prints PASS or FAIL per check; exits 1 if any check fails.
set -uo pipefail

if [ $# -ne 1 ] || [ -z "$1" ]; then
	echo "usage: $0 <base-url>   (e.g. https://gdportal.onrender.com)" >&2
	exit 2
fi
base="${1%/}"

work="$(mktemp -d)"
chmod 700 "$work"
trap 'rm -rf "$work"' EXIT
jar="$work/cookies"

failures=0
pass() { echo "PASS  $1"; }
fail() { echo "FAIL  $1"; failures=$((failures + 1)); }

# A free Render service sleeps; the first request may wait for a cold start.
req() { curl -sS --max-time 90 "$@"; }

# Path (and query) of an absolute or relative URL: https://host/login?x -> /login?x
path_of() { printf '%s' "$1" | sed -E 's#^[a-zA-Z]+://[^/]+##'; }

expect_200() {
	local code
	code="$(req -o /dev/null -w '%{http_code}' "$base$1" 2>/dev/null)"
	if [ "$code" = "200" ]; then pass "GET $1 -> 200"; else fail "GET $1 -> expected 200, got ${code:-no response}"; fi
}

expect_200 /health
expect_200 /health/liveness
expect_200 /login

# A protected page without a session redirects to /login.
read -r code location < <(req -o /dev/null -w '%{http_code} %{redirect_url}\n' "$base/" 2>/dev/null)
if [[ "${code:-}" == 3* ]] && [ "$(path_of "${location:-}")" = "/login" ]; then
	pass "GET / without login -> $code to /login"
else
	fail "GET / without login -> expected a redirect to /login, got ${code:-no response} ${location:-}"
fi

# Admin login with ADMIN_EMAIL / ADMIN_PASSWORD from the caller's environment.
admin_login() {
	if [ -z "${ADMIN_EMAIL:-}" ]; then fail "admin login: ADMIN_EMAIL is not set in the environment"; return; fi
	if [ -z "${ADMIN_PASSWORD:-}" ]; then fail "admin login: ADMIN_PASSWORD is not set in the environment"; return; fi

	local page csrf code location target
	page="$(req -c "$jar" "$base/login" 2>/dev/null)"
	csrf="$(printf '%s' "$page" | grep -o 'name="_csrf" value="[^"]*"' | head -n1 | sed -E 's/.*value="([^"]*)"/\1/')"
	if [ -z "$csrf" ]; then fail "admin login: no CSRF token in the login form"; return; fi

	printf '%s' "$ADMIN_EMAIL" > "$work/username"
	read -r code location < <(printf '%s' "$ADMIN_PASSWORD" | req -b "$jar" -c "$jar" -o /dev/null \
		-w '%{http_code} %{redirect_url}\n' \
		--data-urlencode "_csrf=$csrf" \
		--data-urlencode "username@$work/username" \
		--data-urlencode "password@-" \
		"$base/login" 2>/dev/null)
	target="$(path_of "${location:-}")"
	if [ "${code:-}" = "302" ] && { [ "$target" = "/" ] || [ "$target" = "/?continue" ]; }; then
		pass "admin login -> 302 to /"
	else
		fail "admin login -> expected 302 to /, got ${code:-no response} ${target:-}"
	fi
}
admin_login

[ "$failures" -eq 0 ] || exit 1
