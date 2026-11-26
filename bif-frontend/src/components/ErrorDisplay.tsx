import { ApiError } from '../dtos/problem-details.dto';

interface ErrorDisplayProps {
  error: unknown;
}

export function ErrorDisplay({ error }: ErrorDisplayProps) {
  if (!error) return null;

  if (error instanceof ApiError) {
    const { problem } = error;

    if (problem.campos && Object.keys(problem.campos).length > 0) {
      return (
        <div className="validation-errors">
          <div className="validation-errors__title">{problem.title}</div>
          <ul>
            {Object.entries(problem.campos).map(([campo, mensagem]) => (
              <li key={campo}>
                <strong>{campo}:</strong> {mensagem}
              </li>
            ))}
          </ul>
        </div>
      );
    }

    return <div className="alert alert--error">{problem.detail}</div>;
  }

  if (error instanceof Error) {
    return <div className="alert alert--error">{error.message}</div>;
  }

  return <div className="alert alert--error">Ocorreu um erro inesperado.</div>;
}
