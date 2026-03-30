import { IUserProfile, NewUserProfile } from './user-profile.model';

export const sampleWithRequiredData: IUserProfile = {
  id: 4033,
  keycloakId: 'deselect ravioli fervently',
  firstName: 'Jeanne',
  lastName: 'Raynor',
  email: 'Angie.Lehner@hotmail.com',
  isActive: true,
};

export const sampleWithPartialData: IUserProfile = {
  id: 31140,
  keycloakId: 'overplay alienated',
  firstName: 'Ada',
  lastName: 'Swaniawski',
  email: 'Viviane.Dickens@hotmail.com',
  phone: '(494) 411-5885',
  department: 'qua',
  jobTitle: 'Forward Operations Technician',
  isActive: false,
};

export const sampleWithFullData: IUserProfile = {
  id: 9570,
  keycloakId: 'folklore glisten cuddly',
  firstName: 'Billie',
  lastName: 'Daniel',
  email: 'Helen_Heaney@yahoo.com',
  phone: '1-450-663-0286',
  department: 'anti apud arrogantly',
  jobTitle: 'Legacy Applications Director',
  isActive: true,
};

export const sampleWithNewData: NewUserProfile = {
  keycloakId: 'ick astride awesome',
  firstName: 'Tom',
  lastName: 'Streich',
  email: 'Graciela.Dooley@gmail.com',
  isActive: true,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
