import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { PaymentService } from 'src/app/services/payment.service';


@Component({
  selector: 'app-payment-success',
  template: `<h2>{{message}}</h2>`,
  styleUrls: ['./payment-success.component.css']
})
export class PaymentSuccessComponent implements OnInit {

  constructor(
    private route: ActivatedRoute,
    private paymentService: PaymentService

  ) { }

  message = "Processing payment...";
  ngOnInit(): void {
  const paymentId = this.route.snapshot.queryParamMap.get('paymentId');
  const payerID = this.route.snapshot.queryParamMap.get('PayerID');

  if (paymentId && payerID) {
    this.paymentService.executePayment(paymentId, payerID)
   .subscribe({
          next: (res) => {
            this.message = "Payment Successful!";
            console.log(res);
            localStorage.removeItem('cart');
          },
          error: () => {
            this.message = "Payment Execution Failed!";
          }
        });
    }
  }

}
