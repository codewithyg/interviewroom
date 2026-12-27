import { apiRequest } from '../../lib/api';

export interface DemoWritePolicy {
  enabled: boolean;
  editableQuestionIds: number[];
  editableLearningMaterialIds: number[];
}

function isDemoWritePolicy(data: unknown): data is DemoWritePolicy {
  if (!data || typeof data !== 'object') {
    return false;
  }

  const candidate = data as Record<string, unknown>;
  return (
    typeof candidate.enabled === 'boolean' &&
    Array.isArray(candidate.editableQuestionIds) &&
    candidate.editableQuestionIds.every((id) => typeof id === 'number' && Number.isInteger(id)) &&
    Array.isArray(candidate.editableLearningMaterialIds) &&
    candidate.editableLearningMaterialIds.every(
      (id) => typeof id === 'number' && Number.isInteger(id)
    )
  );
}

/**
 * 데모 쓰기 권한 조회 (GET /demo/write-policy)
 */
export async function getDemoWritePolicy(signal?: AbortSignal): Promise<DemoWritePolicy> {
  const data = await apiRequest<unknown>('/demo/write-policy', {
    method: 'GET',
    headers: {
      'Content-Type': 'application/json',
    },
    signal,
  });

  if (!isDemoWritePolicy(data)) {
    throw new Error('쓰기 권한 응답 형식이 올바르지 않습니다.');
  }

  return data;
}
