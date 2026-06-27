export type Visibility = 'PUBLIC' | 'PRIVATE';
export type CertificateStatus = 'VALID' | 'REVOKED' | 'EXPIRED';

export interface PortfolioCertificate {
  id: number;
  learnerId: number;
  certificateId: number;
  learnerName?: string;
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
  price?: number;
  isPremium?: boolean;
  isPaid?: boolean;
  learnerRating?: number;
  reviewComment?: string;
}

export interface CertificateDetails extends PortfolioCertificate {
  shareToken: string | null;
  publicViewCount: number;
}

export interface VisibilityUpdateDto {
  visibility: Visibility;
}

export interface FeatureUpdateDto {
  featured: boolean;
}

export interface ShareLinkResponseDto {
  portfolioCertificateId: number;
  shareToken: string;
  publicUrl: string;
}

export interface PublicCertificateResponseDto {
  message: string;
  learnerName?: string | null;
  certificateTitle: string;
  courseTitle: string;
  certificateId: number;
  issueDate: string;
  certificateStatus: CertificateStatus;
  skills?: string;
  learnerRating?: number;
  reviewComment?: string;
}
