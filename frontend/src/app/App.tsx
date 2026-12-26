import React from 'react';
import { BrowserRouter, Routes, Route } from 'react-router-dom';
import { AppLayout } from '../components/layout/AppLayout';
import { NotFoundPage } from '../components/NotFoundPage';
import { DashboardPage } from '../features/questions/pages/DashboardPage';
import { QuestionListPage } from '../features/questions/pages/QuestionListPage';
import { QuestionDetailPage } from '../features/questions/pages/QuestionDetailPage';
import { QuestionCreatePage } from '../features/questions/pages/QuestionCreatePage';
import { QuestionEditPage } from '../features/questions/pages/QuestionEditPage';
import { LearningMaterialListPage } from '../features/learning-materials/pages/LearningMaterialListPage';
import { LearningMaterialCreatePage } from '../features/learning-materials/pages/LearningMaterialCreatePage';
import { LearningMaterialDetailPage } from '../features/learning-materials/pages/LearningMaterialDetailPage';
import { LearningMaterialEditPage } from '../features/learning-materials/pages/LearningMaterialEditPage';
import { DemoWritePolicyProvider } from '../features/demo-policy/DemoWritePolicyContext';

const App: React.FC = () => {
  return (
    <DemoWritePolicyProvider>
      <BrowserRouter>
      <Routes>
        {/* Main layout wrapper */}
        <Route element={<AppLayout />}>
          {/* Dashboard route */}
          <Route
            path="/"
            element={<DashboardPage />}
          />
          {/* Question List route */}
          <Route
            path="/questions"
            element={<QuestionListPage />}
          />
          {/* Question Create route */}
          <Route
            path="/questions/new"
            element={<QuestionCreatePage />}
          />
          {/* Question Detail route */}
          <Route
            path="/questions/:id"
            element={<QuestionDetailPage />}
          />
          {/* Question Edit route */}
          <Route
            path="/questions/:id/edit"
            element={<QuestionEditPage />}
          />
          {/* Learning Material List route */}
          <Route
            path="/learning-materials"
            element={<LearningMaterialListPage />}
          />
          {/* Learning Material Create route */}
          <Route
            path="/learning-materials/new"
            element={<LearningMaterialCreatePage />}
          />
          {/* Learning Material Detail route */}
          <Route
            path="/learning-materials/:id"
            element={<LearningMaterialDetailPage />}
          />
          {/* Learning Material Edit route */}
          <Route
            path="/learning-materials/:id/edit"
            element={<LearningMaterialEditPage />}
          />
          {/* Common 404 Not Found route */}
          <Route
            path="*"
            element={<NotFoundPage />}
          />
        </Route>
      </Routes>
    </BrowserRouter>
    </DemoWritePolicyProvider>
  );
};

export default App;

