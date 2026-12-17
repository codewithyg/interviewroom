import React, { useState, useEffect, useCallback, useRef } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import { LearningMaterialForm } from '../components/LearningMaterialForm';
import { ResourceErrorState } from '../../../components/ResourceErrorState';
import {
  getLearningMaterial,
  updateLearningMaterial,
} from '../api/learningMaterialApi';
import { extractFormErrors, getUserErrorMessage, isNotFoundError } from '../../../lib/api';
import type {
  LearningMaterial,
  LearningMaterialUpdateRequest,
} from '../types/learningMaterial';

type FormField = 'title' | 'type' | 'url' | 'note';
const MATERIAL_FORM_FIELDS: readonly FormField[] = ['title', 'type', 'url', 'note'];

export const LearningMaterialEditPage: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();

  const materialId = Number(id);
  const isValidId = Number.isInteger(materialId) && materialId > 0;
  const [material, setMaterial] = useState<LearningMaterial | null>(null);
  const [isLoading, setIsLoading] = useState<boolean>(true);
  const [error, setError] = useState<unknown>(null);

  const [isSubmitting, setIsSubmitting] = useState<boolean>(false);
  const [submitError, setSubmitError] = useState<string | null>(null);
  const [serverErrors, setServerErrors] = useState<Partial<Record<FormField, string>>>({});

  const abortControllerRef = useRef<AbortController | null>(null);

  const fetchMaterial = useCallback(async () => {
    if (!isValidId) {
      setIsLoading(false);
      setMaterial(null);
      setError(null);
      return;
    }

    abortControllerRef.current?.abort();
    const controller = new AbortController();
    abortControllerRef.current = controller;

    setIsLoading(true);
    setError(null);
    try {
      const data = await getLearningMaterial(materialId, controller.signal);
      setMaterial(data);
    } catch (err) {
      if (controller.signal.aborted || (err instanceof DOMException && err.name === 'AbortError')) {
        return;
      }
      setError(err);
    } finally {
      if (!controller.signal.aborted) {
        setIsLoading(false);
      }
    }
  }, [isValidId, materialId]);

  useEffect(() => {
    void fetchMaterial();
    return () => {
      abortControllerRef.current?.abort();
    };
  }, [fetchMaterial]);

  const handleSubmit = async (data: LearningMaterialUpdateRequest) => {
    setIsSubmitting(true);
    setSubmitError(null);
    setServerErrors({});

    try {
      await updateLearningMaterial(materialId, data);
      navigate(`/learning-materials/${materialId}`);
    } catch (err) {
      const parsed = extractFormErrors(
        err,
        MATERIAL_FORM_FIELDS,
        '학습 자료를 수정하는 도중 오류가 발생했습니다.'
      );
      setServerErrors(parsed.fieldErrors);
      setSubmitError(parsed.submitError);
    } finally {
      setIsSubmitting(false);
    }
  };

  const handleCancel = () => {
    navigate(`/learning-materials/${materialId}`);
  };

  if (isLoading) {
    return (
      <div className="flex flex-col items-center justify-center py-24 space-y-4">
        <div className="w-8 h-8 border-4 border-indigo-500 border-t-transparent rounded-full animate-spin"></div>
        <p className="text-zinc-400 text-xs">
          학습 자료를 불러오는 중입니다...
        </p>
      </div>
    );
  }

  if (!isValidId || error || !material) {
    const isNotFound = !isValidId || isNotFoundError(error);
    return (
      <ResourceErrorState
        isNotFound={isNotFound}
        notFoundTitle="학습 자료를 찾을 수 없음"
        notFoundDescription="수정할 학습 자료를 찾을 수 없거나 이미 삭제되었습니다."
        errorMessage={getUserErrorMessage(error, '학습 자료 정보를 불러오는 중 오류가 발생했습니다.')}
        backTo="/learning-materials"
        backLabel="학습 자료 목록으로"
        onRetry={() => void fetchMaterial()}
      />
    );
  }

  return (
    <div className="space-y-6 max-w-4xl w-full mx-auto">
      {/* Top Navigation / Breadcrumb */}
      <div className="flex items-center space-x-2 text-xs text-zinc-500">
        <Link to="/learning-materials" className="hover:text-zinc-300 transition-colors">
          학습 자료
        </Link>
        <span>/</span>
        <Link to={`/learning-materials/${materialId}`} className="font-mono hover:text-zinc-300 transition-colors">
          #{String(materialId).padStart(3, '0')}
        </Link>
        <span>/</span>
        <span className="text-zinc-400">수정</span>
      </div>

      <div className="space-y-1">
        <h2 className="text-xl font-bold tracking-tight text-zinc-100">
          학습 자료 수정
        </h2>
        <p className="text-xs text-zinc-400">
          학습 자료의 제목, 유형, URL 및 참고 메모를 수정합니다.
        </p>
      </div>

      <LearningMaterialForm
        initialData={material}
        onSubmit={handleSubmit}
        onCancel={handleCancel}
        isSubmitting={isSubmitting}
        submitError={submitError}
        serverErrors={serverErrors}
        submitLabel="저장"
        submittingLabel="저장 중..."
      />
    </div>
  );
};
