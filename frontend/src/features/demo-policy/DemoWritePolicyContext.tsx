import React, {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useRef,
  useState,
} from 'react';
import { getDemoWritePolicy, type DemoWritePolicy } from './demoWritePolicyApi';

export type DemoWritePolicyStatus = 'loading' | 'ready' | 'error';

interface DemoWritePolicyContextValue {
  status: DemoWritePolicyStatus;
  policy: DemoWritePolicy | null;
  isLoading: boolean;
  isError: boolean;
  isPolicyEnabled: boolean;
  canEditQuestion: (questionId: number) => boolean;
  canEditLearningMaterial: (materialId: number) => boolean;
  refreshPolicy: () => Promise<void>;
}

const DemoWritePolicyContext = createContext<DemoWritePolicyContextValue | null>(null);

export const DemoWritePolicyProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [status, setStatus] = useState<DemoWritePolicyStatus>('loading');
  const [policy, setPolicy] = useState<DemoWritePolicy | null>(null);

  const abortControllerRef = useRef<AbortController | null>(null);
  const latestRequestIdRef = useRef<number>(0);

  const refreshPolicy = useCallback(async () => {
    abortControllerRef.current?.abort();
    const controller = new AbortController();
    abortControllerRef.current = controller;

    const requestId = ++latestRequestIdRef.current;

    try {
      const data = await getDemoWritePolicy(controller.signal);
      if (controller.signal.aborted || requestId !== latestRequestIdRef.current) {
        return;
      }
      setPolicy(data);
      setStatus('ready');
    } catch (err) {
      if (controller.signal.aborted || (err instanceof DOMException && err.name === 'AbortError')) {
        return;
      }
      if (requestId !== latestRequestIdRef.current) {
        return;
      }
      setPolicy(null);
      setStatus('error');
    }
  }, []);

  useEffect(() => {
    void refreshPolicy();
    return () => {
      abortControllerRef.current?.abort();
    };
  }, [refreshPolicy]);

  useEffect(() => {
    const handleFocus = () => {
      void refreshPolicy();
    };

    const handleVisibilityChange = () => {
      if (document.visibilityState === 'visible') {
        void refreshPolicy();
      }
    };

    window.addEventListener('focus', handleFocus);
    document.addEventListener('visibilitychange', handleVisibilityChange);

    return () => {
      window.removeEventListener('focus', handleFocus);
      document.removeEventListener('visibilitychange', handleVisibilityChange);
    };
  }, [refreshPolicy]);

  const editableQuestionIdSet = useMemo(() => {
    if (status !== 'ready' || !policy || !policy.enabled) {
      return null;
    }
    return new Set(policy.editableQuestionIds);
  }, [status, policy]);

  const canEditQuestion = useCallback(
    (questionId: number): boolean => {
      if (status !== 'ready' || !policy) {
        return false;
      }
      if (!policy.enabled) {
        return true;
      }
      return editableQuestionIdSet?.has(questionId) ?? false;
    },
    [status, policy, editableQuestionIdSet]
  );

  const editableLearningMaterialIdSet = useMemo(() => {
    if (status !== 'ready' || !policy || !policy.enabled) {
      return null;
    }
    return new Set(policy.editableLearningMaterialIds);
  }, [status, policy]);

  const canEditLearningMaterial = useCallback(
    (materialId: number): boolean => {
      if (status !== 'ready' || !policy) {
        return false;
      }
      if (!policy.enabled) {
        return true;
      }
      return editableLearningMaterialIdSet?.has(materialId) ?? false;
    },
    [status, policy, editableLearningMaterialIdSet]
  );

  const value = useMemo<DemoWritePolicyContextValue>(
    () => ({
      status,
      policy,
      isLoading: status === 'loading',
      isError: status === 'error',
      isPolicyEnabled: status === 'ready' && policy?.enabled === true,
      canEditQuestion,
      canEditLearningMaterial,
      refreshPolicy,
    }),
    [status, policy, canEditQuestion, canEditLearningMaterial, refreshPolicy]
  );

  return (
    <DemoWritePolicyContext.Provider value={value}>
      {children}
    </DemoWritePolicyContext.Provider>
  );
};

export function useDemoWritePolicy(): DemoWritePolicyContextValue {
  const context = useContext(DemoWritePolicyContext);
  if (!context) {
    throw new Error('useDemoWritePolicy must be used within a DemoWritePolicyProvider.');
  }
  return context;
}
