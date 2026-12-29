export interface Account {
  id: string;
  balance: number;
  creatAt: string; // même nom que le champ Java BankAccount.creatAt
  type: string;
  customerId: number;
}

export enum RequestStatus {
  SUCCESS = 'SUCCESS',
  ERROR = 'ERROR',
}

export interface AccountListState {
  status: RequestStatus;
  data?: Account[];
  error?: string;
}
