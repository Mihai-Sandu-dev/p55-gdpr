// Keeps the Render free service awake so scheduled jobs (deadline alerts) run.
// Pings the liveness probe, which does not touch the database, so Neon can sleep.
export default {
  async scheduled(event, env, ctx) {
    const res = await fetch(env.HEALTH_URL, { headers: { "user-agent": "gdportal-keepalive" } });
    if (!res.ok) {
      throw new Error(`keep-alive: ${env.HEALTH_URL} answered ${res.status}`);
    }
  },
};
