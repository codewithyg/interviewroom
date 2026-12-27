import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { createLearningMaterial } from '../api/learningMaterialApi';
import { LearningMaterialForm } from '../components/LearningMaterialForm';
import type { LearningMaterialCreateRequest } from '../types/learningMaterial';
import { extractFormErrors, isForbiddenError } from '../../../lib/api';
import { useDemoWritePolicy } from '../../demo-policy/DemoWritePolicyContext';

type FormField = 'title' | 'type' | 'url' | 'note';
const MATERIAL_FORM_FIELDS: readonly FormField[] = ['title', 'type', 'url', 'note'];

export const LearningMaterialCreatePage: React.FC = () => {
  const navigate = useNavigate();
  const { refreshPolicy } = useDemoWritePolicy();
  const [isSubmitting, setIsSubmitting] = useState<boolean>(false);
  const [submitError, setSubmitError] = useState<string | null>(null);
  const [serverErrors, setServerErrors] = useState<Partial<Record<FormField, string>>>({});

  const handleSubmit = async (data: LearningMaterialCreateRequest) => {
    setIsSubmitting(true);
    setSubmitError(null);
    setServerErrors({});

    try {
      const created = await createLearningMaterial(data);
      await refreshPolicy();
      if (created && created.id) {
        navigate(`/learning-materials/${created.id}`);
      } else {
        navigate('/learning-materials');
      }
    } catch (err) {
      if (isForbiddenError(err)) {
        void refreshPolicy();
      }
      const parsed = extractFormErrors(
        err,
        MATERIAL_FORM_FIELDS,
        '학습 자료를 등록하는 도중 오류가 발생했습니다.'
      );
      setServerErrors(parsed.fieldErrors);
      setSubmitError(parsed.submitError);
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
      <div className="flex items-center space-x-2 text-xs text-zinc-500">
        <Link to="/learning-materials" className="hover:text-zinc-300 transition-colors">
          학습 자료
        </Link>
        <span>/</span>
        <span className="text-zinc-400">학습 자료 등록</span>
      </div>

      <div className="space-y-1">
        <h2 className="text-xl font-bold tracking-tight text-zinc-100">
          학습 자료 등록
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
        submitLabel="등록"
        submittingLabel="등록 중..."
      />
    </div>
  );
};
