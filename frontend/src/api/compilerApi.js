const API_BASE_URL =
  import.meta.env.VITE_API_BASE_URL || 'http://localhost:9080/api/compiler';

/**
 * Sends MathScript source code to the Spring Boot ANTLR4 compiler backend.
 */
export async function compileSource(sourceCode) {
  let response;
  try {
    response = await fetch(`${API_BASE_URL}/compile`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({ sourceCode })
    });
  } catch (err) {
    throw new Error(
      `Unable to reach the MathCompiler backend at ${API_BASE_URL}. Please make sure the Spring Boot server is running.`
    );
  }

  let data = null;
  try {
    data = await response.json();
  } catch {
    throw new Error(`Backend returned an invalid response (HTTP ${response.status}).`);
  }

  if (!response.ok && !data) {
    throw new Error(`Compilation request failed with HTTP ${response.status}.`);
  }

  return data;
}

/**
 * Checks whether the Spring Boot backend is running and reachable.
 */
export async function checkBackendHealth() {
  const controller = new AbortController();
  const timeout = setTimeout(() => controller.abort(), 3000);
  try {
    const response = await fetch(`${API_BASE_URL}/health`, {
      method: 'GET',
      signal: controller.signal
    });
    if (!response.ok) {
      return { online: false };
    }
    const data = await response.json();
    return { online: data.status === 'UP', info: data };
  } catch {
    return { online: false };
  } finally {
    clearTimeout(timeout);
  }
}
