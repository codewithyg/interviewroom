import React, { useState, useEffect } from 'react';
import { useParams, Link, useNavigate } from 'react-router-dom';
import { ArrowLeft, Edit2, Trash2, Calendar, Clock, ExternalLink, AlertCircle, FileText } from 'lucide-react';
import { Badge } from '../../../components/ui/Badge';
import {
  getLearningMaterial,
  deleteLearningMaterial as deleteLearningMaterialApi,
} from '../api/learningMaterialApi';
import type { LearningMaterial } from '../types/learningMaterial';

export const LearningMaterialDetailPage: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();

  const materialId = Number(id);
  const [material, setMaterial] = useState<LearningMaterial | null>(null);
  const [isLoading, setIsLoading] = useState<boolean>(true);
  const [error, setError] = useState<Error | null>(null);
  const [actionError, setActionError] = useState<string | null>(null);
  const [isDeleting, setIsDeleting] = useState<boolean>(false);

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
        setError(err instanceof Error ? err : new Error('학습 자료 상세 정보를 불러오는 데 실패했습니다.'));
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

  const handleDelete = async () => {
    if (!window.confirm('정말로 이 학습 자료를 삭제하시겠습니까?')) {
      return;
    }

    setIsDeleting(true);
    setActionError(null);
    try {
      await deleteLearningMaterialApi(materialId);
      navigate('/learning-materials');
    } catch (err) {
      setActionError(
        err instanceof Error ? err.message : '학습 자료를 삭제하는 데 실패했습니다.'
      );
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
          {error ? error.message : '해당 학습 자료를 찾을 수 없거나 이미 삭제되었습니다.'}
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
      {/* Back navigation */}
      <Link
        to="/learning-materials"
        className="inline-flex items-center space-x-2 text-xs font-mono text-zinc-500 hover:text-zinc-300 transition-colors"
      >
        <ArrowLeft className="w-4 h-4" />
        <span>BACK_TO_LIST</span>
      </Link>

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
              Created: {formatDate(material.createdAt)}
            </span>
            <span className="flex items-center gap-1">
              <Clock className="w-3.5 h-3.5" />
              Updated: {formatDate(material.updatedAt)}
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
          <span className="text-[10px] font-mono font-semibold uppercase tracking-widest text-indigo-400">
            TITLE
          </span>
          <h2 className="text-lg md:text-xl font-bold text-zinc-100 tracking-tight leading-relaxed">
            {material.title}
          </h2>
        </div>

        {/* URL Area */}
        <div className="space-y-2">
          <span className="text-[10px] font-mono font-semibold uppercase tracking-widest text-sky-400">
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
            <p className="text-xs font-mono text-zinc-500">등록된 URL이 없습니다.</p>
          )}
        </div>

        {/* Note Area */}
        <div className="space-y-2">
          <div className="flex items-center justify-between">
            <span className="text-[10px] font-mono font-semibold uppercase tracking-widest text-emerald-400">
              NOTE / REFERENCE
            </span>
            <div className="flex items-center space-x-1.5 text-zinc-600 font-mono text-[10px]">
              <FileText className="w-3.5 h-3.5" />
              <span>PLAINTEXT</span>
            </div>
          </div>
          {material.note ? (
            <div className="bg-zinc-950 border border-zinc-800 p-6 rounded-md font-mono text-sm leading-relaxed text-zinc-300 overflow-x-auto whitespace-pre-wrap">
              {material.note}
            </div>
          ) : (
            <p className="text-xs font-mono text-zinc-500">등록된 참고 메모가 없습니다.</p>
          )}
        </div>

        {/* Action Buttons */}
        <div className="flex items-center justify-end space-x-3 pt-6 border-t border-zinc-800/60">
          <button
            type="button"
            onClick={handleDelete}
            disabled={isDeleting}
            className="inline-flex items-center gap-1.5 px-4 py-2 border border-red-900/30 hover:border-red-500/50 hover:bg-red-950/20 active:bg-red-950/40 text-red-400 hover:text-red-300 rounded text-xs font-mono font-medium transition-all duration-150 disabled:opacity-50 disabled:cursor-not-allowed cursor-pointer"
          >
            <Trash2 className="w-3.5 h-3.5" />
            <span>{isDeleting ? 'DELETING...' : 'DELETE'}</span>
          </button>
          <Link
            to={`/learning-materials/${material.id}/edit`}
            className="inline-flex items-center gap-1.5 px-4 py-2 bg-zinc-800 hover:bg-zinc-700 border border-zinc-700 text-zinc-200 hover:text-zinc-100 rounded text-xs font-mono font-medium transition-all duration-150"
          >
            <Edit2 className="w-3.5 h-3.5" />
            <span>EDIT_MATERIAL</span>
          </Link>
        </div>
      </div>
    </div>
  );
};
