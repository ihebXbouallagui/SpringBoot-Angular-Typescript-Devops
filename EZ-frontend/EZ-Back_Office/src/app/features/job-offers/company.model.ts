export interface Company {
  idCompany?: number;
  nameCompany: string;
  cityCompany: string;
  emailCompany?: string;
  phoneCompany?: string;
  locationCompany: string;
  latitude?: number;
  longitude?: number;
  jobOffers?: any[];
}
