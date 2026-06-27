import { Company } from './company.model';

export interface JobOffer {
  idJoboffer?: number;
  nameJoboffer: string;
  descriptionOffer: string;
  contratTypeoffer: string;
  offerSalary: string;
  offerDate: string | Date;        
  deadlineOffer: string | Date;    
  skillsOffer: string;
  postulationNumber?: number | null;
  offerStatus: string;      
  company?: Company | null;         
}
