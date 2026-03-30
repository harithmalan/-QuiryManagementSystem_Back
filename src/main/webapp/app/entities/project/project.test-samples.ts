import dayjs from 'dayjs/esm';

import { IProject, NewProject } from './project.model';

export const sampleWithRequiredData: IProject = {
  id: 22823,
  projectName: 'anxiously',
  projectCode: 'despite step quash',
  isActive: false,
};

export const sampleWithPartialData: IProject = {
  id: 26103,
  projectName: 'yowza doubtfully',
  projectCode: 'yesterday',
  startDate: dayjs('2026-03-30'),
  isActive: true,
};

export const sampleWithFullData: IProject = {
  id: 1375,
  projectName: 'tray pack hydrolyze',
  projectCode: 'as',
  description: '../fake-data/blob/hipster.txt',
  startDate: dayjs('2026-03-29'),
  goLiveDate: dayjs('2026-03-30'),
  isActive: true,
};

export const sampleWithNewData: NewProject = {
  projectName: 'zowie vice',
  projectCode: 'ew to',
  isActive: false,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
