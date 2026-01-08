import { useState } from 'react';
import { Button } from './ui';
import {
  Attribute,
  ATTRIBUTE_LABELS,
  Condition,
  CONDITION_DESCRIPTIONS,
  type Expression,
  type Alert,
} from '../types/alert';

interface AlertFormProps {
  initialData?: Alert;
  onSubmit: (expression: Expression) => void;
  onCancel: () => void;
  isLoading?: boolean;
}

export function AlertForm({
  initialData,
  onSubmit,
  onCancel,
  isLoading = false,
}: AlertFormProps) {
  const [attribute, setAttribute] = useState<Attribute>(
    initialData?.expression.attribute || Attribute.TEMPERATURE
  );
  const [condition, setCondition] = useState<Condition>(
    initialData?.expression.condition || Condition.GREATER
  );
  const [value, setValue] = useState<string>(
    initialData?.expression.value?.toString() || ''
  );

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();

    const numericValue = parseFloat(value);
    const finalValue = isNaN(numericValue) ? value : numericValue;

    onSubmit({
      attribute,
      condition,
      value: finalValue,
    });
  };

  return (
    <form onSubmit={handleSubmit} className="space-y-6">
      <div>
        <label
          htmlFor="attribute"
          className="block text-sm font-medium text-gray-700 mb-2"
        >
          Attribute
        </label>
        <select
          id="attribute"
          value={attribute}
          onChange={(e) => setAttribute(e.target.value as Attribute)}
          className="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
        >
          {Object.values(Attribute).map((attr) => (
            <option key={attr} value={attr}>
              {ATTRIBUTE_LABELS[attr]}
            </option>
          ))}
        </select>
      </div>

      <div>
        <label
          htmlFor="condition"
          className="block text-sm font-medium text-gray-700 mb-2"
        >
          Condition
        </label>
        <select
          id="condition"
          value={condition}
          onChange={(e) => setCondition(e.target.value as Condition)}
          className="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
        >
          {Object.values(Condition).map((cond) => (
            <option key={cond} value={cond}>
              {CONDITION_DESCRIPTIONS[cond]}
            </option>
          ))}
        </select>
      </div>

      <div>
        <label
          htmlFor="value"
          className="block text-sm font-medium text-gray-700 mb-2"
        >
          Threshold Value
        </label>
        <input
          type="text"
          id="value"
          value={value}
          onChange={(e) => setValue(e.target.value)}
          placeholder="Enter threshold value"
          required
          className="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
        />
      </div>

      <div className="flex justify-end gap-3 pt-4 border-t border-gray-200">
        <Button type="button" variant="secondary" onClick={onCancel}>
          Cancel
        </Button>
        <Button type="submit" isLoading={isLoading}>
          {initialData ? 'Update Alert' : 'Create Alert'}
        </Button>
      </div>
    </form>
  );
}
