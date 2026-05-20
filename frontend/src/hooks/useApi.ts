import { useState, useCallback } from 'react'

interface ApiState<T> {
  data: T | null
  loading: boolean
  error: string | null
}

export function useApi<T>() {
  const [state, setState] = useState<ApiState<T>>({ data: null, loading: false, error: null })

  const request = useCallback(async (url: string, options?: RequestInit) => {
    setState({ data: null, loading: true, error: null })
    try {
      const res = await fetch(url, {
        headers: { 'Content-Type': 'application/json', ...options?.headers },
        ...options,
      })
      if (!res.ok) throw new Error(await res.text())
      const data = await res.json()
      setState({ data, loading: false, error: null })
      return data
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : 'Unknown error'
      setState({ data: null, loading: false, error: msg })
      return null
    }
  }, [])

  return { ...state, request }
}
