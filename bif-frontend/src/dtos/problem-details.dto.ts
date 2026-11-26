export interface ProblemDetailsDTO {
  type: string;
  title: string;
  status: number;
  detail: string;
  instance: string;
  campos?: Record<string, string>;
}

export class ApiError extends Error {
  public readonly problem: ProblemDetailsDTO;

  constructor(problem: ProblemDetailsDTO) {
    super(problem.detail);
    this.name = 'ApiError';
    this.problem = problem;
  }

  get status(): number {
    return this.problem.status;
  }

  get campos(): Record<string, string> | undefined {
    return this.problem.campos;
  }
}
