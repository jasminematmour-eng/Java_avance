import { AsyncPipe } from '@angular/common';
import { HttpClient, HttpDownloadProgressEvent, HttpEventType, HttpParams } from '@angular/common/http';
import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MarkdownComponent } from 'ngx-markdown';
import { catchError, filter, map, Observable, of } from 'rxjs';

const BOT_URL = 'http://localhost:9999/EBANK-BOT';
const ERROR_MESSAGE = 'Le bot ne répond pas. Vérifiez la gateway et ebank-bot.';

@Component({
  selector: 'app-bot-ui',
  imports: [AsyncPipe, FormsModule, MarkdownComponent],
  templateUrl: './bot-ui.html',
  styleUrl: './bot-ui.css',
})
export class BotUi {
  private readonly http = inject(HttpClient);
  query = '';
  response$?: Observable<string>;

  // Réponse complète en une seule fois
  askAgent() {
    if (!this.query.trim()) return;
    this.response$ = this.http
      .get(`${BOT_URL}/chat`, { params: this.params(), responseType: 'text' })
      .pipe(catchError(() => of(ERROR_MESSAGE)));
  }

  // Réponse affichée au fur et à mesure
  askAgentStream() {
    if (!this.query.trim()) return;
    this.response$ = this.http
      .get(`${BOT_URL}/chatStream`, {
        params: this.params(),
        responseType: 'text',
        observe: 'events',
        reportProgress: true,
      })
      .pipe(
        filter(
          (event) =>
            event.type === HttpEventType.DownloadProgress || event.type === HttpEventType.Response,
        ),
        map((event) =>
          event.type === HttpEventType.Response
            ? (event.body ?? '')
            : ((event as HttpDownloadProgressEvent).partialText ?? ''),
        ),
        catchError(() => of(ERROR_MESSAGE)),
      );
  }

  private params() {
    return new HttpParams().set('query', this.query);
  }
}
