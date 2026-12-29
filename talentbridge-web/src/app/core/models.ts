export type Role = 'ADMIN' | 'RECRUITER' | 'CANDIDATE';
export interface User { id: number; email: string; fullName: string; phone?: string;
  companyId: number | null; enabled: boolean; roles: Role[]; }
export interface AuthResponse { token: string; user: User; }
export interface Page<T> { content: T[]; page: number; size: number; totalElements: number; totalPages: number; }
export interface Offer { id: number; companyId: number; companyName: string; title: string;
  description: string; responsibilities?: string; location: string; contractType: string;
  educationLevel: string; minExperienceYears: number; requiredSkills: string[];
  preferredSkills: string[]; status: string; publishedAt?: string; }
export interface Experience { title: string; company: string; startDate: string; endDate: string | null; description: string; }
export interface Education { level: string; school: string; field: string; graduationYear: number | null; }
export interface Certification { name: string; issuer: string; obtainedYear: number | null; }
export interface Project { name: string; description: string; url: string; }
export interface Profile { fullName: string; phone: string; location: string; headline: string; summary: string;
  skills: string[]; experiences: Experience[]; educations: Education[];
  certifications: Certification[]; projects: Project[]; }
export interface Cv { id: number; fileName: string; contentType: string; size: number; uploadedAt: string; }
export interface Application { id: number; offerId: number; offerTitle: string;
  offer: { companyName: string | null; location: string | null; status: string } | null;
  status: string; appliedAt: string; coverLetter?: string;
  history: { status: string; changedAt: string }[];
  interviews: { id: number; scheduledAt: string; type: string; locationOrLink: string; status: string }[]; }

export interface Weights { requiredSkills: number; preferredSkills: number; experience: number; education: number; semantic: number; }
export interface ManagedOffer extends Offer { weights: Weights; }
export interface RecruiterApplication extends Application { candidateName: string; candidateEmail: string;
  comments: { id: number; content: string; createdAt: string }[]; }
export interface Match { applicationId: number; candidateName: string; totalScore: number; breakdown: Weights;
  matched: { skill: string; required: boolean; evidence: string }[];
  missingRequired: string[]; missingPreferred: string[]; experienceYears: number; explanation: string; }
export interface Similar { applicationId: number; candidateName: string; similarity: number; }
