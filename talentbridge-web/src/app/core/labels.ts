export const STATUS: Record<string, string> = { APPLIED: 'Envoyée', CV_SCREENING: 'Examen du CV',
  SHORTLISTED: 'Présélection', INTERVIEW: 'Entretien', ACCEPTED: 'Acceptée', REJECTED: 'Refusée' };
export const CONTRACT: Record<string, string> = { CDI: 'CDI', CDD: 'CDD', SIVP: 'SIVP',
  INTERNSHIP: 'Stage', FREELANCE: 'Freelance' };
export const LEVEL: Record<string, string> = { NONE: 'Sans diplôme', BAC: 'Bac', BTS: 'BTS',
  LICENCE: 'Licence', ENGINEER: 'Ingénieur', MASTER: 'Master', DOCTORATE: 'Doctorat' };

export const STATUS_COLOR: Record<string, string> = { APPLIED: '#4f7fe8', CV_SCREENING: '#8b6cf0',
  SHORTLISTED: '#46bdb8', INTERVIEW: '#f2a945', ACCEPTED: '#2fb785', REJECTED: '#ee7fc0' };
export const errorText = (e: any): string =>
  e.error?.errors?.join(', ') ?? e.error?.detail ?? 'Opération impossible';
