import React, { useState, useEffect, useCallback, useRef } from 'react';
import { useParams, Link, useNavigate, useLocation } from 'react-router-dom';
import { ArrowLeft, Edit2, Trash2, Calendar, Clock, ExternalLink, FileText } from 'lucide-react';
import { Badge } from '../../../components/ui/Badge';
import { ResourceErrorState } from '../../../components/ResourceErrorState';
import {
  getLearningMaterial,
  deleteLearningMaterial as deleteLearningMaterialApi,
} from '../api/learningMaterialApi';
import { getUserErrorMessage, isForbiddenError, isNotFoundError } from '../../../lib/api';
import { useDemoWritePolicy } from '../../demo-policy/DemoWritePolicyContext';
import type { LearningMaterial } from '../types/learningMaterial';

export const LearningMaterialDetailPage: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const location = useLocation();
  const { canEditLearningMaterial, refreshPolicy } = useDemoWritePolicy();
  const rawFrom = (location.state as { from?: unknown } | null)?.from;
  const returnTo =
    typeof rawFrom === 'string' && rawFrom.startsWith('/learning-materials')
      ? rawFrom
      : '/learning-materials';

  const materialId = Number(id);
  const isValidId = Number.isInteger(materialId) && materialId > 0;
  const [material, setMaterial] = useState<LearningMaterial | null>(null);
  const [isLoading, setIsLoading] = useState<boolean>(true);
  const [error, setError] = useState<unknown>(null);
  const [actionError, setActionError] = useState<string | null>(null);
  const [isDeleting, setIsDeleting] = useState<boolean>(false);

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

  const handleDelete = async () => {
    if (!window.confirm('정말로 이 학습 자료를 삭제하시겠습니까?')) {
      return;
    }

    setIsDeleting(true);
    setActionError(null);
    try {
      await deleteLearningMaterialApi(materialId);
      await refreshPolicy();
      navigate(returnTo, { replace: true });
    } catch (err) {
      if (isForbiddenError(err)) {
        void refreshPolicy();
      }
      setActionError(getUserErrorMessage(err, '학습 자료를 삭제하는 데 실패했습니다.'));
      setIsDeleting(false);
    }
  };

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleDateString('ko-KR', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit',
    });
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
        notFoundDescription="요청하신 학습 자료를 찾을 수 없거나 이미 삭제되었습니다."
        errorMessage={getUserErrorMessage(error, '학습 자료 상세 정보를 불러오는 중 오류가 발생했습니다.')}
        backTo="/learning-materials"
        backLabel="학습 자료 목록으로"
        onRetry={() => void fetchMaterial()}
      />
    );
  }

  return (
    <div className="space-y-6 max-w-4xl w-full mx-auto">
      {/* Back navigation */}
      <Link
        to={returnTo}
        className="inline-flex items-center space-x-2 text-xs text-zinc-500 hover:text-zinc-300 transition-colors"
      >
        <ArrowLeft className="w-4 h-4" />
        <span>목록으로</span>
      </Link>

      <div className="space-y-1">
        <h2 className="text-xl font-bold tracking-tight text-zinc-100">
          학습 자료 상세
        </h2>
      </div>

      {/* Main Detail Card */}
      <div className="bg-zinc-900 border border-zinc-800 rounded-lg p-6 md:p-8 space-y-6 shadow-sm">
        {/* Header Metadata */}
        <div className="flex flex-wrap items-center gap-3 border-b border-zinc-800 pb-5">
          <span className="font-mono text-xs text-zinc-500">
            #{String(material.id).padStart(3, '0')}
          </span>
          <Badge type="learningMaterialType" value={material.type} />

          <div className="ml-auto flex flex-wrap items-center gap-4 text-xs font-mono text-zinc-500">
            <span className="flex items-center gap-1">
              <Calendar className="w-3.5 h-3.5" />
              등록일: {formatDate(material.createdAt)}
            </span>
            <span className="flex items-center gap-1">
              <Clock className="w-3.5 h-3.5" />
              수정일: {formatDate(material.updatedAt)}
            </span>
          </div>
        </div>

        {actionError && (
          <div className="p-3 bg-red-950/30 border border-red-900/50 rounded text-xs text-red-400 font-mono">
            {actionError}
          </div>
        )}

        {/* Title Area */}
        <div className="space-y-2">
          <span className="text-xs font-semibold text-indigo-400">
            제목
          </span>
          <h3 className="text-lg md:text-xl font-bold text-zinc-100 tracking-tight leading-relaxed">
            {material.title}
          </h3>
        </div>

        {/* URL Area */}
        <div className="space-y-2">
          <span className="text-xs font-semibold text-sky-400">
            URL
          </span>
          {material.url ? (
            <div className="bg-zinc-950 border border-zinc-800 p-4 rounded-md">
              <a
                href={material.url}
                target="_blank"
                rel="noopener noreferrer"
                className="inline-flex items-center gap-2 text-sm font-mono text-indigo-400 hover:text-indigo-300 break-all transition-colors"
              >
                <span>{material.url}</span>
                <ExternalLink className="w-3.5 h-3.5 shrink-0" />
              </a>
            </div>
          ) : (
            <p className="text-xs text-zinc-500">등록된 URL이 없습니다.</p>
          )}
        </div>

        {/* Note Area */}
        <div className="space-y-2">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold text-emerald-400">
              메모
            </span>
            <div className="flex items-center space-x-1.5 text-zinc-600 text-[10px]">
              <FileText className="w-3.5 h-3.5" />
              <span>일반 텍스트</span>
            </div>
          </div>
          {material.note ? (
            <div className="bg-zinc-950 border border-zinc-800 p-6 rounded-md font-mono text-sm leading-relaxed text-zinc-300 overflow-x-auto whitespace-pre-wrap">
              {material.note}
            </div>
          ) : (
            <p className="text-xs text-zinc-500">등록된 참고 메모가 없습니다.</p>
          )}
        </div>

        {/* Action Buttons */}
        {canEditLearningMaterial(material.id) && (
          <div className="flex items-center justify-end space-x-3 pt-6 border-t border-zinc-800/60">
            <button
              type="button"
              onClick={handleDelete}
              disabled={isDeleting}
              className="inline-flex items-center gap-1.5 px-4 py-2 border border-red-900/30 hover:border-red-500/50 hover:bg-red-950/20 active:bg-red-950/40 text-red-400 hover:text-red-300 rounded text-xs font-medium transition-all duration-150 disabled:opacity-50 disabled:cursor-not-allowed cursor-pointer"
            >
              <Trash2 className="w-3.5 h-3.5" />
              <span>{isDeleting ? '삭제 중...' : '삭제'}</span>
            </button>
            <Link
              to={`/learning-materials/${material.id}/edit`}
              className="inline-flex items-center gap-1.5 px-4 py-2 bg-zinc-800 hover:bg-zinc-700 border border-zinc-700 text-zinc-200 hover:text-zinc-100 rounded text-xs font-medium transition-all duration-150"
            >
              <Edit2 className="w-3.5 h-3.5" />
              <span>수정</span>
            </Link>
          </div>
        )}
      </div>
    </div>
  );
};
