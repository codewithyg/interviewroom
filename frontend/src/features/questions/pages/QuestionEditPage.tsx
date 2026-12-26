import React, { useState, useEffect, useCallback, useRef } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import { QuestionForm, type QuestionFormField } from '../components/QuestionForm';
import { ResourceErrorState } from '../../../components/ResourceErrorState';
import { getQuestion, updateQuestion as updateQuestionApi } from '../api/questionApi';
import { extractFormErrors, getUserErrorMessage, isForbiddenError, isNotFoundError } from '../../../lib/api';
import { useDemoWritePolicy } from '../../demo-policy/DemoWritePolicyContext';
import { WritePolicyNotice } from '../../demo-policy/WritePolicyNotice';
import type { InterviewQuestionDetail } from '../types/question';

const QUESTION_FORM_FIELDS: readonly QuestionFormField[] = [
  'question',
  'answer',
  'category',
  'difficulty',
  'questionType',
];

export const QuestionEditPage: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const {
    isLoading: isPolicyLoading,
    isError: isPolicyError,
    canEditQuestion,
    refreshPolicy,
  } = useDemoWritePolicy();

  const questionId = Number(id);
  const isValidId = Number.isInteger(questionId) && questionId > 0;
  const canEdit = isValidId && canEditQuestion(questionId);
  const [question, setQuestion] = useState<InterviewQuestionDetail | null>(null);
  const [isLoading, setIsLoading] = useState<boolean>(true);
  const [error, setError] = useState<unknown>(null);

  const [isSubmitting, setIsSubmitting] = useState<boolean>(false);
  const [submitError, setSubmitError] = useState<string | null>(null);
  const [serverErrors, setServerErrors] = useState<Partial<Record<QuestionFormField, string>>>({});

  const abortControllerRef = useRef<AbortController | null>(null);

  const fetchQuestion = useCallback(async () => {
    if (!isValidId) {
      setIsLoading(false);
      setQuestion(null);
      setError(null);
      return;
    }

    abortControllerRef.current?.abort();
    const controller = new AbortController();
    abortControllerRef.current = controller;

    setIsLoading(true);
    setError(null);
    try {
      const data = await getQuestion(questionId, controller.signal);
      setQuestion(data);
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
  }, [isValidId, questionId]);

  useEffect(() => {
    if (!canEdit) {
      return;
    }
    void fetchQuestion();
    return () => {
      abortControllerRef.current?.abort();
    };
  }, [canEdit, fetchQuestion]);

  const handleSubmit = async (data: {
    question: string;
    answer: string;
    category: InterviewQuestionDetail['category'];
    difficulty: InterviewQuestionDetail['difficulty'];
    questionType: InterviewQuestionDetail['questionType'];
  }) => {
    setIsSubmitting(true);
    setSubmitError(null);
    setServerErrors({});
    try {
      await updateQuestionApi(questionId, data);
      navigate(`/questions/${questionId}`);
    } catch (err) {
      if (isForbiddenError(err)) {
        void refreshPolicy();
      }
      const parsed = extractFormErrors(
        err,
        QUESTION_FORM_FIELDS,
        '질문을 수정하는 도중 오류가 발생했습니다.'
      );
      setServerErrors(parsed.fieldErrors);
      setSubmitError(parsed.submitError);
    } finally {
      setIsSubmitting(false);
    }
  };

  const handleCancel = () => {
    navigate(`/questions/${questionId}`);
  };

  if (isPolicyLoading) {
    return (
      <div className="flex flex-col items-center justify-center py-24 space-y-4">
        <div className="w-8 h-8 border-4 border-indigo-500 border-t-transparent rounded-full animate-spin"></div>
        <p className="text-zinc-400 text-xs">권한 정보를 확인하는 중...</p>
      </div>
    );
  }

  if (!isValidId) {
    return (
      <ResourceErrorState
        isNotFound={true}
        notFoundTitle="질문을 찾을 수 없음"
        notFoundDescription="수정할 질문을 찾을 수 없거나 이미 삭제되었습니다."
        backTo="/questions"
        backLabel="면접 질문 목록으로"
      />
    );
  }

  if (isPolicyError) {
    return (
      <WritePolicyNotice
        isError
        title="수정 권한을 확인할 수 없습니다"
        description="권한 정보를 불러오지 못해 편집 화면을 표시할 수 없습니다. 잠시 후 다시 시도해 주세요."
        backTo={`/questions/${questionId}`}
        backLabel="질문 상세로 돌아가기"
        onRetry={() => void refreshPolicy()}
      />
    );
  }

  if (!canEdit) {
    return (
      <WritePolicyNotice
        title="질문 수정 권한이 없습니다"
        description="현재 세션에서는 이 질문을 수정할 수 없습니다."
        backTo={`/questions/${questionId}`}
        backLabel="질문 상세로 돌아가기"
      />
    );
  }

  if (isLoading) {
    return (
      <div className="flex flex-col items-center justify-center py-24 space-y-4">
        <div className="w-8 h-8 border-4 border-indigo-500 border-t-transparent rounded-full animate-spin"></div>
        <p className="text-zinc-400 text-xs">질문 정보를 불러오는 중...</p>
      </div>
    );
  }

  if (error || !question) {
    const isNotFound = isNotFoundError(error);
    return (
      <ResourceErrorState
        isNotFound={isNotFound}
        notFoundTitle="질문을 찾을 수 없음"
        notFoundDescription="수정할 질문을 찾을 수 없거나 이미 삭제되었습니다."
        errorMessage={getUserErrorMessage(error, '질문 정보를 불러오는 중 오류가 발생했습니다.')}
        backTo="/questions"
        backLabel="면접 질문 목록으로"
        onRetry={() => void fetchQuestion()}
      />
    );
  }

  return (
    <div className="space-y-6 max-w-4xl w-full mx-auto">
      {/* Top Navigation / Breadcrumb */}
      <div className="flex items-center space-x-2 text-xs text-zinc-550">
        <Link to="/questions" className="hover:text-zinc-300 transition-colors">면접 질문</Link>
        <span>/</span>
        <Link to={`/questions/${questionId}`} className="font-mono hover:text-zinc-300 transition-colors">
          #{String(questionId).padStart(3, '0')}
        </Link>
        <span>/</span>
        <span className="text-zinc-400">수정</span>
      </div>

      <div className="space-y-1">
        <h2 className="text-xl font-bold tracking-tight text-zinc-100">
          면접 질문 수정
        </h2>
        <p className="text-xs text-zinc-450">
          질문 메타데이터와 참고 해설의 오타를 바로잡고 수정합니다.
        </p>
      </div>

      {/* Reusable QuestionForm with initial data */}
      <QuestionForm
        initialData={question}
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

