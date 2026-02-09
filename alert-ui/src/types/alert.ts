// Matches backend enum de.ertjon.alertmanager.model.Attribute
export const Attribute = {
  TEMPERATURE: 'TEMPERATURE',
  VOLTAGE: 'VOLTAGE',
  CURRENT: 'CURRENT',
  STATUS: 'STATUS',
} as const;

export type Attribute = (typeof Attribute)[keyof typeof Attribute];

// Matches backend enum de.ertjon.alertmanager.model.Condition
export const Condition = {
  LESS: 'LESS',
  LESS_OR_EQUAL: 'LESS_OR_EQUAL',
  EQUAL: 'EQUAL',
  GREATER: 'GREATER',
  GREATER_OR_EQUAL: 'GREATER_OR_EQUAL',
  NOT_EQUAL: 'NOT_EQUAL',
} as const;

export type Condition = (typeof Condition)[keyof typeof Condition];

// Matches backend de.ertjon.alertmanager.model.Expression
export interface Expression {
  attribute: Attribute;
  condition: Condition;
  value: string | number;
}

// Matches backend de.ertjon.alertmanager.model.Alert
export interface Alert {
  id: string;
  user?: string;
  expression: Expression;
  active: boolean;
}

// Request DTO for creating alerts
export interface CreateAlertRequest {
  expression: Expression;
}

// Warning event from SSE stream (matches stream-processing Warning record)
export interface Warning {
  user: string;
  chargerId: string;
  timestamp: string;
  temperature: number;
  voltage: number;
  current: number;
  errorCode: string;
  status: string;
}

// Stats from Flink (matches stream-processing LogTypeCount record)
export interface LogTypeStat {
  logType: string;
  count: number;
}

// Display helpers
export const ATTRIBUTE_LABELS: Record<Attribute, string> = {
  [Attribute.TEMPERATURE]: 'Temperature',
  [Attribute.VOLTAGE]: 'Voltage',
  [Attribute.CURRENT]: 'Current',
  [Attribute.STATUS]: 'Status',
};

export const CONDITION_LABELS: Record<Condition, string> = {
  [Condition.LESS]: '<',
  [Condition.LESS_OR_EQUAL]: '≤',
  [Condition.EQUAL]: '=',
  [Condition.GREATER]: '>',
  [Condition.GREATER_OR_EQUAL]: '≥',
  [Condition.NOT_EQUAL]: '≠',
};

export const CONDITION_DESCRIPTIONS: Record<Condition, string> = {
  [Condition.LESS]: 'Less than',
  [Condition.LESS_OR_EQUAL]: 'Less than or equal',
  [Condition.EQUAL]: 'Equal to',
  [Condition.GREATER]: 'Greater than',
  [Condition.GREATER_OR_EQUAL]: 'Greater than or equal',
  [Condition.NOT_EQUAL]: 'Not equal to',
};
