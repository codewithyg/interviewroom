import React, { useState, useEffect } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import { ArrowLeft, AlertCircle } from 'lucide-react';
import { LearningMaterialForm } from '../components/LearningMaterialForm';
import {
  getLearningMaterial,
  updateLearningMaterial,
  LearningMaterialApiError,
} from '../api/learningMaterialApi';
import type {
  LearningMaterial,
  LearningMaterialUpdateRequest,
} from '../types/learningMaterial';

type FormField = 'title' | 'type' | 'url' | 'note';

export const LearningMaterialEditPage: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();

  const materialId = Number(id);
  const [material, setMaterial] = useState<LearningMaterial | null>(null);
  const [isLoading, setIsLoading] = useState<boolean>(true);
  const [error, setError] = useState<Error | null>(null);

  const [isSubmitting, setIsSubmitting] = useState<boolean>(false);
  const [submitError, setSubmitError] = useState<string | null>(null);
  const [serverErrors, setServerErrors] = useState<Partial<Record<FormField, string>>>({});

  useEffect(() => {
    const controller = new AbortController();

    const fetchMaterial = async () => {
      setIsLoading(true);
      setError(null);
      try {
        const data = await getLearningMaterial(materialId, controller.signal);
        setMaterial(data);
      } catch (err) {
        if (controller.signal.aborted || (err instanceof DOMException && err.name === 'AbortError')) {
          return;
        }
        setError(err instanceof Error ? err : new Error('학습 자료를 불러오는 데 실패했습니다.'));
      } finally {
        if (!controller.signal.aborted) {
          setIsLoading(false);
        }
      }
    };

    if (!isNaN(materialId) && materialId > 0) {
      void fetchMaterial();
    } else {
      setIsLoading(false);
      setError(new Error('올바르지 않은 학습 자료 ID입니다.'));
    }

    return () => {
      controller.abort();
    };
  }, [materialId]);

  const handleSubmit = async (data: LearningMaterialUpdateRequest) => {
    setIsSubmitting(true);
    setSubmitError(null);
    setServerErrors({});

    try {
      await updateLearningMaterial(materialId, data);
      navigate(`/learning-materials/${materialId}`);
    } catch (err) {
      if (err instanceof LearningMaterialApiError) {
        setSubmitError(err.message);
        const mappedErrors: Partial<Record<FormField, string>> = {};
        for (const fieldError of err.errors) {
          if (
            fieldError.field === 'title' ||
            fieldError.field === 'type' ||
            fieldError.field === 'url' ||
            fieldError.field === 'note'
          ) {
            mappedErrors[fieldError.field] = fieldError.message;
          }
        }
        setServerErrors(mappedErrors);
      } else {
        setSubmitError(err instanceof Error ? err.message : '학습 자료를 수정하는 도중 오류가 발생했습니다.');
      }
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
        <p className="text-zinc-400 text-xs font-mono uppercase tracking-wider">
          LOADING_LEARNING_MATERIAL_DETAILS...
        </p>
      </div>
    );
  }

  if (error || !material) {
    return (
      <div className="text-center py-16 space-y-4 max-w-md mx-auto">
        <AlertCircle className="w-8 h-8 text-zinc-500 mx-auto" />
        <p className="text-zinc-400 text-sm font-semibold">
          {error ? error.message : '수정할 학습 자료를 찾을 수 없습니다.'}
        </p>
        <Link
          to="/learning-materials"
          className="inline-flex items-center space-x-2 text-xs font-mono text-indigo-400 hover:text-indigo-300"
        >
          <ArrowLeft className="w-3.5 h-3.5" />
          <span>BACK_TO_MATERIALS</span>
        </Link>
      </div>
    );
  }

  return (
    <div className="space-y-6 max-w-4xl w-full mx-auto">
      {/* Top Navigation / Breadcrumb */}
      <div className="flex items-center space-x-2 text-xs font-mono text-zinc-500">
        <Link to="/learning-materials" className="hover:text-zinc-300 transition-colors">
          LEARNING_MATERIALS
        </Link>
        <span>/</span>
        <Link to={`/learning-materials/${materialId}`} className="hover:text-zinc-300 transition-colors">
          #{String(materialId).padStart(3, '0')}
        </Link>
        <span>/</span>
        <span className="text-zinc-400">EDIT</span>
      </div>

      <div className="space-y-1">
        <h2 className="text-xl font-bold tracking-tight text-zinc-100">
          Edit Learning Material #{String(materialId).padStart(3, '0')}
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
      />
    </div>
  );
};
