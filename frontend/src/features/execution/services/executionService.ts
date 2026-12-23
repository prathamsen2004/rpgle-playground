export interface ExecutionDiagnostic {
  category: string
  message: string
  line: number | null
  column: number | null
}

export interface ExecuteResponse {
  success: boolean
  output: string[]
  diagnostics: ExecutionDiagnostic[]
  executionTimeMs: number
}

export async function executeRpgProgram(
  source: string,
): Promise<ExecuteResponse> {
  const apiBaseUrl = (import.meta.env.VITE_API_BASE_URL ?? '').replace(/\/+$/, '')
  const response = await fetch(`${apiBaseUrl}/api/v1/execute`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify({ source }),
  })

  const data = await response.json().catch(() => null)

  if (!response.ok || !data || typeof data.success !== 'boolean') {
    throw new Error(
      `Backend returned an invalid response (HTTP ${response.status}).`,
    )
  }

  return data as ExecuteResponse
}
