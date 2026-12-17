import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { Link } from 'react-router-dom';
import { BookOpen, ExternalLink, Link2, Plus, Unlink, AlertCircle } from 'lucide-react';
import { Badge } from '../../../components/ui/Badge';
import {
  getLearningMaterials,
  getQuestionLearningMaterials,
  linkQuestionLearningMaterial,
  unlinkQuestionLearningMaterial,
} from '../../learning-materials/api/learningMaterialApi';
import {
  LEARNING_MATERIAL_TYPE_LABELS,
  type LearningMaterial,
} from '../../learning-materials/types/learningMaterial';

const MAX_LINKED_MATERIALS = 5;

interface QuestionLearningMaterialsSectionProps {
  questionId: number;
}

export const QuestionLearningMaterialsSection: React.FC<QuestionLearningMaterialsSectionProps> = ({
  questionId,
}) => {
  const [linkedMaterials, setLinkedMaterials] = useState<LearningMaterial[]>([]);
  const [allMaterials, setAllMaterials] = useState<LearningMaterial[]>([]);
  const [selectedMaterialId, setSelectedMaterialId] = useState<string>('');
  const [isLoading, setIsLoading] = useState<boolean>(true);
  const [loadError, setLoadError] = useState<string | null>(null);
  const [actionError, setActionError] = useState<string | null>(null);
  const [isLinking, setIsLinking] = useState<boolean>(false);
  const [unlinkingId, setUnlinkingId] = useState<number | null>(null);

  const abortControllerRef = useRef<AbortController | null>(null);
  const latestRequestIdRef = useRef<number>(0);

  const fetchData = useCallback(async () => {
    abortControllerRef.current?.abort();
    const controller = new AbortController();
    abortControllerRef.current = controller;

    const requestId = ++latestRequestIdRef.current;
    setIsLoading(true);
    setLoadError(null);

    try {
      const [linked, all] = await Promise.all([
        getQuestionLearningMaterials(questionId, controller.signal),
        getLearningMaterials(controller.signal),
      ]);
      if (requestId !== latestRequestIdRef.current) {
        return;
      }
      setLinkedMaterials(linked);
      setAllMaterials(all);
    } catch (err) {
      if (controller.signal.aborted || (err instanceof DOMException && err.name === 'AbortError')) {
        return;
      }
      if (requestId !== latestRequestIdRef.current) {
        return;
      }
      setLoadError(
        err instanceof Error ? err.message : '학습 자료 정보를 불러오는 중 오류가 발생했습니다.'
      );
    } finally {
      if (requestId === latestRequestIdRef.current) {
        setIsLoading(false);
      }
    }
  }, [questionId]);

  useEffect(() => {
    void fetchData();
    return () => {
      abortControllerRef.current?.abort();
    };
  }, [fetchData]);

  const availableMaterials = useMemo(() => {
    const linkedIds = new Set(linkedMaterials.map((item) => item.id));
    return allMaterials.filter((item) => !linkedIds.has(item.id));
  }, [allMaterials, linkedMaterials]);

  useEffect(() => {
    if (availableMaterials.length === 0) {
      setSelectedMaterialId('');
      return;
    }
    const stillValid = availableMaterials.some((m) => String(m.id) === selectedMaterialId);
    if (!stillValid) {
      setSelectedMaterialId(String(availableMaterials[0].id));
    }
  }, [availableMaterials, selectedMaterialId]);

  const isMaxReached = linkedMaterials.length >= MAX_LINKED_MATERIALS;
  const isProcessing = isLinking || unlinkingId !== null;

  const refreshLinkedMaterials = async () => {
    const refreshed = await getQuestionLearningMaterials(questionId);
    setLinkedMaterials(refreshed);
  };

  const handleLink = async () => {
    if (isProcessing || isMaxReached || !selectedMaterialId) return;
    const materialId = Number(selectedMaterialId);
    if (isNaN(materialId) || materialId <= 0) return;

    setIsLinking(true);
    setActionError(null);
    try {
      await linkQuestionLearningMaterial(questionId, materialId);
      await refreshLinkedMaterials();
    } catch (err) {
      setActionError(
        err instanceof Error ? err.message : '학습 자료를 연결하는 중 오류가 발생했습니다.'
      );
    } finally {
      setIsLinking(false);
    }
  };

  const handleUnlink = async (materialId: number) => {
    if (isProcessing) return;

    setUnlinkingId(materialId);
    setActionError(null);
    try {
      await unlinkQuestionLearningMaterial(questionId, materialId);
      await refreshLinkedMaterials();
    } catch (err) {
      setActionError(
        err instanceof Error ? err.message : '학습 자료 연결을 해제하는 중 오류가 발생했습니다.'
      );
    } finally {
      setUnlinkingId(null);
    }
  };

  return (
    <section className="bg-zinc-900 border border-zinc-800 rounded-lg p-6 md:p-8 space-y-5 shadow-sm">
      {/* Section Header */}
      <div className="flex flex-wrap items-center justify-between gap-3 border-b border-zinc-800 pb-4">
        <div className="flex items-center gap-2.5">
          <BookOpen className="w-4 h-4 text-indigo-400" />
          <h3 className="text-sm font-semibold text-zinc-100">학습 자료</h3>
          <span className="text-[11px] font-mono bg-zinc-950 border border-zinc-800 text-zinc-400 px-2 py-0.5 rounded-full">
            {linkedMaterials.length} / {MAX_LINKED_MATERIALS}
          </span>
        </div>

        <Link
          to="/learning-materials/new"
          className="inline-flex items-center gap-1 text-xs font-mono text-indigo-400 hover:text-indigo-300 transition-colors"
        >
          <Plus className="w-3.5 h-3.5" />
          <span>새 학습 자료 등록</span>
        </Link>
      </div>

      {isLoading ? (
        <div className="flex items-center gap-3 py-6 text-xs font-mono text-zinc-400">
          <div className="w-4 h-4 border-2 border-indigo-500 border-t-transparent rounded-full animate-spin" />
          <span>LOADING_LEARNING_MATERIALS...</span>
        </div>
      ) : loadError ? (
        <div className="bg-red-950/10 border border-red-900/30 p-4 rounded-md flex items-center justify-between gap-4">
          <div className="flex items-center gap-2.5 text-xs text-red-400 font-mono">
            <AlertCircle className="w-4 h-4 shrink-0" />
            <span>{loadError}</span>
          </div>
          <button
            type="button"
            onClick={() => void fetchData()}
            className="px-3 py-1 bg-zinc-800 hover:bg-zinc-700 text-zinc-200 text-xs font-mono rounded border border-zinc-700 transition-colors cursor-pointer shrink-0"
          >
            RETRY
          </button>
        </div>
      ) : (
        <div className="space-y-5">
          {actionError && (
            <div className="p-3 bg-red-950/30 border border-red-900/50 rounded text-xs text-red-400 font-mono">
              {actionError}
            </div>
          )}

          {/* Linked Materials List */}
          {linkedMaterials.length === 0 ? (
            <div className="text-center py-8 bg-zinc-950/40 border border-zinc-800 border-dashed rounded-md">
              <p className="text-zinc-500 text-xs">연결된 학습 자료가 없습니다.</p>
            </div>
          ) : (
            <ul className="divide-y divide-zinc-800/70 bg-zinc-950/60 border border-zinc-800 rounded-md overflow-hidden">
              {linkedMaterials.map((material) => (
                <li
                  key={material.id}
                  className="flex items-center justify-between gap-4 px-4 py-3 hover:bg-zinc-900/50 transition-colors"
                >
                  <div className="flex items-center gap-3 min-w-0">
                    <Badge type="learningMaterialType" value={material.type} />
                    <Link
                      to={`/learning-materials/${material.id}`}
                      className="text-sm font-medium text-zinc-200 hover:text-indigo-400 transition-colors truncate inline-flex items-center gap-1.5"
                      title={material.title}
                    >
                      <span className="truncate">{material.title}</span>
                      <ExternalLink className="w-3 h-3 shrink-0 text-zinc-500" />
                    </Link>
                  </div>

                  <button
                    type="button"
                    onClick={() => void handleUnlink(material.id)}
                    disabled={isProcessing}
                    aria-label={`${material.title} 연결 해제`}
                    className="inline-flex items-center gap-1 px-2.5 py-1 border border-zinc-800 hover:border-red-500/40 hover:bg-red-950/20 text-zinc-400 hover:text-red-300 rounded text-xs font-mono transition-colors disabled:opacity-40 disabled:cursor-not-allowed cursor-pointer shrink-0"
                  >
                    <Unlink className="w-3 h-3" />
                    <span>{unlinkingId === material.id ? '해제 중...' : '해제'}</span>
                  </button>
                </li>
              ))}
            </ul>
          )}

          {/* Link Material Controls */}
          <div className="bg-zinc-950/70 border border-zinc-800/80 rounded-md p-4 space-y-3">
            <div className="flex items-center justify-between">
              <span className="text-xs font-mono font-semibold uppercase tracking-wider text-zinc-400 flex items-center gap-1.5">
                <Link2 className="w-3.5 h-3.5 text-indigo-400" />
                <span>자료 연결</span>
              </span>
              {isMaxReached && (
                <span className="text-[11px] font-mono text-amber-400">
                  최대 {MAX_LINKED_MATERIALS}개 연결됨 (해제 후 추가 가능)
                </span>
              )}
            </div>

            {allMaterials.length === 0 ? (
              <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-2 text-xs text-zinc-400">
                <span>등록된 학습 자료가 없습니다.</span>
                <Link
                  to="/learning-materials/new"
                  className="inline-flex items-center gap-1 text-indigo-400 hover:text-indigo-300 font-medium"
                >
                  <span>학습 자료 등록하러 가기 &rarr;</span>
                </Link>
              </div>
            ) : isMaxReached ? (
              <p className="text-xs text-zinc-500">
                질문당 최대 {MAX_LINKED_MATERIALS}개의 학습 자료만 연결할 수 있습니다. 기존 연결을 해제하면 다른 자료를 연결할 수 있습니다.
              </p>
            ) : availableMaterials.length === 0 ? (
              <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-2 text-xs text-zinc-500">
                <span>등록된 모든 학습 자료가 이미 이 질문에 연결되어 있습니다.</span>
                <Link
                  to="/learning-materials/new"
                  className="inline-flex items-center gap-1 text-indigo-400 hover:text-indigo-300 font-medium"
                >
                  <span>새 학습 자료 등록 &rarr;</span>
                </Link>
              </div>
            ) : (
              <div className="flex flex-col sm:flex-row items-stretch sm:items-center gap-3">
                <select
                  aria-label="연결할 학습 자료 선택"
                  value={selectedMaterialId}
                  onChange={(e) => setSelectedMaterialId(e.target.value)}
                  disabled={isProcessing}
                  className="flex-1 bg-zinc-900 border border-zinc-800 text-zinc-200 text-xs sm:text-sm rounded px-3 py-2 focus:outline-none focus:border-indigo-500 focus:ring-1 focus:ring-indigo-500 disabled:opacity-50"
                >
                  {availableMaterials.map((material) => (
                    <option key={material.id} value={String(material.id)}>
                      [{LEARNING_MATERIAL_TYPE_LABELS[material.type]}] {material.title}
                    </option>
                  ))}
                </select>

                <button
                  type="button"
                  onClick={() => void handleLink()}
                  disabled={isProcessing || !selectedMaterialId}
                  className="inline-flex items-center justify-center gap-1.5 px-4 py-2 bg-indigo-600 hover:bg-indigo-500 active:bg-indigo-700 text-white rounded text-xs font-mono font-medium transition-colors disabled:opacity-50 disabled:cursor-not-allowed cursor-pointer shrink-0"
                >
                  <Plus className="w-3.5 h-3.5" />
                  <span>{isLinking ? '연결 중...' : '자료 연결'}</span>
                </button>
              </div>
            )}
          </div>
        </div>
      )}
    </section>
  );
};
