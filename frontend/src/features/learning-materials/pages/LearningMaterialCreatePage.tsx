import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { createLearningMaterial, LearningMaterialApiError } from '../api/learningMaterialApi';
import { LearningMaterialForm } from '../components/LearningMaterialForm';
import type { LearningMaterialCreateRequest } from '../types/learningMaterial';

type FormField = 'title' | 'type' | 'url' | 'note';

export const LearningMaterialCreatePage: React.FC = () => {
  const navigate = useNavigate();
  const [isSubmitting, setIsSubmitting] = useState<boolean>(false);
  const [submitError, setSubmitError] = useState<string | null>(null);
  const [serverErrors, setServerErrors] = useState<Partial<Record<FormField, string>>>({});

  const handleSubmit = async (data: LearningMaterialCreateRequest) => {
    setIsSubmitting(true);
    setSubmitError(null);
    setServerErrors({});

    try {
      await createLearningMaterial(data);
      navigate('/learning-materials');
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
        setSubmitError(err instanceof Error ? err.message : '학습 자료를 등록하는 도중 오류가 발생했습니다.');
      }
    } finally {
      setIsSubmitting(false);
    }
  };

  const handleCancel = () => {
    navigate('/learning-materials');
  };

  return (
    <div className="space-y-6 max-w-4xl w-full mx-auto">
      {/* Top Navigation / Breadcrumb */}
      <div className="flex items-center space-x-2 text-xs font-mono text-zinc-500">
        <Link to="/learning-materials" className="hover:text-zinc-300 transition-colors">
          LEARNING_MATERIALS
        </Link>
        <span>/</span>
        <span className="text-zinc-400">NEW_MATERIAL</span>
      </div>

      <div className="space-y-1">
        <h2 className="text-xl font-bold tracking-tight text-zinc-100">
          Create New Learning Material
        </h2>
        <p className="text-xs text-zinc-400">
          새로운 학습 자료를 등록해 목록에서 관리합니다.
        </p>
      </div>

      <LearningMaterialForm
        onSubmit={handleSubmit}
        onCancel={handleCancel}
        isSubmitting={isSubmitting}
        submitError={submitError}
        serverErrors={serverErrors}
      />
    </div>
  );
};
