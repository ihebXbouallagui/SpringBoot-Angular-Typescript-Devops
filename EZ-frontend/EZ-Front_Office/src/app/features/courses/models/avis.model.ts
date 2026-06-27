export interface Avis {
  id?: number;
  formationId: number;
  studentEmail?: string;
  studentName: string;
  rating: number;
  comment: string;
  createdAt?: string;
  reponse?: string;
  likes?: number;
  dislikes?: number;
  hasTopReviewerBadge?: boolean;
}
