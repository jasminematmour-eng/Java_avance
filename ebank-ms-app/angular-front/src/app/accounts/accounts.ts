import { AsyncPipe, DatePipe, DecimalPipe } from '@angular/common';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Component, inject, OnInit } from '@angular/core';
import { catchError, map, Observable, of } from 'rxjs';
import { Account, AccountListState, RequestStatus } from '../model/account.model';

@Component({
  selector: 'app-accounts',
  imports: [AsyncPipe, DatePipe, DecimalPipe],
  templateUrl: './accounts.html',
  styleUrl: './accounts.css',
})
export class Accounts implements OnInit {
  private readonly http = inject(HttpClient);
  protected readonly RequestStatus = RequestStatus;
  accounts$!: Observable<AccountListState>;

  ngOnInit() {
    this.accounts$ = this.http
      .get<Account[]>('http://localhost:9999/EBANK-SERVICE/accounts')
      .pipe(
        map((data) => ({ status: RequestStatus.SUCCESS, data })),
        catchError((err: HttpErrorResponse) =>
          of({ status: RequestStatus.ERROR, error: err.message }),
        ),
      );
  }
}
