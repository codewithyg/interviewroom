export const API_BASE_URL =
  import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api/v1';

export const SERVER_ERROR_MESSAGE =
  '서버 오류가 발생했습니다. 잠시 후 다시 시도해 주세요.';
export const NETWORK_ERROR_MESSAGE =
  '네트워크 연결에 문제가 발생했습니다. 잠시 후 다시 시도해 주세요.';

export interface ApiFieldError {
  field: string;
  message: string;
}

export interface ApiErrorResponse {
  status: number;
  message: string;
  errors?: ApiFieldError[];
}

export class ApiError extends Error {
  status: number;
  errors: ApiFieldError[];

  constructor(status: number, message: string, errors: ApiFieldError[] = []) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.errors = errors;
  }
}

export function isNotFoundError(err: unknown): boolean {
  return err instanceof ApiError && err.status === 404;
}

export function isForbiddenError(err: unknown): boolean {
  return err instanceof ApiError && err.status === 403;
}

export function getUserErrorMessage(err: unknown, fallbackMessage: string): string {
  if (err instanceof ApiError) {
    return err.message;
  }
  return fallbackMessage;
}

export function extractFormErrors<T extends string>(
  err: unknown,
  validFields: readonly T[],
  fallbackMessage: string
): {
  fieldErrors: Partial<Record<T, string>>;
  submitError: string | null;
} {
  if (!(err instanceof ApiError)) {
    return { fieldErrors: {}, submitError: fallbackMessage };
  }

  if (err.status === 400 && err.errors.length > 0) {
    const fieldErrors: Partial<Record<T, string>> = {};
    const unmappedMessages: string[] = [];

    for (const item of err.errors) {
      if (validFields.includes(item.field as T)) {
        const key = item.field as T;
        if (!fieldErrors[key]) {
          fieldErrors[key] = item.message;
        }
      } else if (item.message) {
        unmappedMessages.push(item.message);
      }
    }

    if (unmappedMessages.length > 0) {
      return {
        fieldErrors,
        submitError: unmappedMessages.join(' '),
      };
    }

    if (Object.keys(fieldErrors).length === 0) {
      return {
        fieldErrors,
        submitError: err.message,
      };
    }

    return {
      fieldErrors,
      submitError: null,
    };
  }

  return {
    fieldErrors: {},
    submitError: err.message,
  };
}

function getDefaultClientErrorMessage(status: number): string {
  switch (status) {
    case 400:
      return '잘못된 요청입니다. 입력 내용을 확인해 주세요.';
    case 401:
      return '인증이 필요합니다.';
    case 403:
      return '접근 권한이 없습니다.';
    case 404:
      return '요청한 리소스를 찾을 수 없습니다.';
    case 409:
      return '요청을 처리할 수 없는 상태입니다.';
    default:
      return '요청 처리 중 오류가 발생했습니다.';
  }
}

function parseFieldErrors(rawErrors: unknown): ApiFieldError[] {
  if (!Array.isArray(rawErrors)) {
    return [];
  }

  return rawErrors.filter(
    (item): item is ApiFieldError =>
      Boolean(item) &&
      typeof item === 'object' &&
      typeof (item as ApiFieldError).field === 'string' &&
      typeof (item as ApiFieldError).message === 'string'
  );
}

async function handleResponse<T>(response: Response): Promise<T> {
  if (!response.ok) {
    let status = response.status;
    let parsedMessage: string | null = null;
    let fieldErrors: ApiFieldError[] = [];

    try {
      const text = await response.text();
      if (text) {
        const errorData = JSON.parse(text) as Partial<ApiErrorResponse>;
        if (errorData && typeof errorData === 'object') {
          if (typeof errorData.status === 'number') {
            status = errorData.status;
          }
          if (typeof errorData.message === 'string' && errorData.message.trim()) {
            parsedMessage = errorData.message.trim();
          }
          fieldErrors = parseFieldErrors(errorData.errors);
        }
      }
    } catch {
      // 응답 본문이 비어 있거나 JSON이 아닌 경우 기본 한국어 오류 문구 사용
    }

    if (status >= 500) {
      throw new ApiError(status, SERVER_ERROR_MESSAGE);
    }

    throw new ApiError(
      status,
      parsedMessage ?? getDefaultClientErrorMessage(status),
      fieldErrors
    );
  }

  if (response.status === 204) {
    return null as unknown as T;
  }

  try {
    return (await response.json()) as T;
  } catch {
    throw new ApiError(response.status, SERVER_ERROR_MESSAGE);
  }
}

export async function apiRequest<T>(
  pathOrUrl: string,
  init?: RequestInit
): Promise<T> {
  const url =
    pathOrUrl.startsWith('http://') || pathOrUrl.startsWith('https://')
      ? pathOrUrl
      : `${API_BASE_URL}${pathOrUrl}`;

  let response: Response;
  try {
    response = await fetch(url, init);
  } catch (err) {
    if (err instanceof DOMException && err.name === 'AbortError') {
      throw err;
    }
    throw new ApiError(0, NETWORK_ERROR_MESSAGE);
  }

  return handleResponse<T>(response);
}
