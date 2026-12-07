import { HttpInterceptorFn }
    from '@angular/common/http';

import { finalize } from 'rxjs';

export const loggingInterceptor: HttpInterceptorFn =
    (request, next) => {

        const startedAt = performance.now();

        return next(request)
            .pipe(
                finalize(() => {

                    const duration =
                        performance.now() - startedAt;

                    console.log(
                        request.method,
                        `${duration.toFixed(1)} ms`
                    );
                })
            );
    };