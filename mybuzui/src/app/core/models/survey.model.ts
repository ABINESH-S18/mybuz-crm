export enum SurveyStatus {
  DRAFT = 'DRAFT',
  ACTIVE = 'ACTIVE',
  PAUSED = 'PAUSED',
  CLOSED = 'CLOSED'
}

export enum QuestionType {
  TEXT = 'TEXT',
  TEXTAREA = 'TEXTAREA',
  SINGLE_CHOICE = 'SINGLE_CHOICE',
  MULTIPLE_CHOICE = 'MULTIPLE_CHOICE',
  RATING = 'RATING',
  DATE = 'DATE',
  EMAIL = 'EMAIL',
  NUMBER = 'NUMBER',
  YES_NO = 'YES_NO'
}

export interface Survey {
  id?: string;
  title: string;
  description?: string;
  status?: SurveyStatus;
  isAnonymous?: boolean;
  allowMultipleResponses?: boolean;
  startDate?: string;
  endDate?: string;
  thankYouMessage?: string;
  redirectUrl?: string;
  createdBy?: string;
  createdAt?: string;
  updatedAt?: string;
  questions?: Question[];
  responseCount?: number;
  completeResponseCount?: number;
}

export interface Question {
  id?: string;
  surveyId: string;
  questionText: string;
  questionType: QuestionType;
  isRequired?: boolean;
  displayOrder?: number;
  options?: string[];
  validationRules?: any;
}

export interface SurveyResponse {
  id?: string;
  surveyId: string;
  respondentId?: string;
  respondentEmail?: string;
  respondentName?: string;
  isComplete?: boolean;
  submittedAt?: string;
  startedAt?: string;
  createdAt?: string;
  answers?: Answer[];
}

export interface Answer {
  id?: string;
  responseId: string;
  questionId: string;
  answerText?: string;
  answerValue?: any;
}


