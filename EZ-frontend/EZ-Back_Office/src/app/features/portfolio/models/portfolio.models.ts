export enum CertificateStatus {
  VALID = 'VALID',
  REVOKED = 'REVOKED',
  EXPIRED = 'EXPIRED'
}

export enum Visibility {
  PUBLIC = 'PUBLIC',
  PRIVATE = 'PRIVATE'
}

export interface PortfolioCertificate {
  id: number;
  learnerId: number;
  learnerName?: string;
  certificateId: number;
  certificateTitle: string;
  courseTitle: string;
  issueDate: string;
  certificateStatus: CertificateStatus;
  visibility: Visibility;
  shareEnabled: boolean;
  featured: boolean;
  archived: boolean;
  addedAt: string;
  updatedAt: string;
  publicViewCount?: number;
  skills?: string;
  completenessScore?: number;
  isPaid?: boolean;
  learnerRating?: number;
  reviewComment?: string;
}

export interface ManualPortfolioCreateDto {
  learnerId: number;
  learnerName: string;
  certificateId: number;
  certificateTitle: string;
  courseTitle: string;
  issueDate: string;
  certificateStatus: CertificateStatus;
  visibility?: Visibility;
  featured?: boolean;
  skills?: string;
  ratingValue?: number;
  reviewComment?: string;
}

export interface AdminStats {
  total: number;
  active: number;
  archived: number;
  public: number;
  featured: number;
  activeShares: number;
  totalViews: number;
  topViewed: PortfolioCertificate[];
}
