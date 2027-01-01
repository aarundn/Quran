// Runs on the server, so visitors never see the link of the Sheet.
export async function POST(request) {
  try {
    const email = String((await request.formData()).get('email') ?? '');
    const response = await fetch(process.env.SHEET_URL, {
      method: 'POST',
      body: new URLSearchParams({ email }),
    });
    const { ok } = await response.json(); // Google answers its own errors with a page, not JSON.
    return Response.json({ ok }, { status: ok ? 200 : 400 });
  } catch {
    return Response.json({ ok: false }, { status: 502 });
  }
}
