@import ezybiller.models.InvoiceType
@import java.time.format.DateTimeFormatter

@param ezybiller.models.Tenant tenant
@param ezybiller.models.Invoice invoice
<html lang="en">
<head>
    <style>
        @page {
            /* dimensions for the whole page */
            size: A5;

            margin: 0;
        }

        html {
            /* off-white, so body edge is visible in browser */
            background: #eee;
        }

        .order {
            /* A5 dimensions */
            height: 210mm;
            width: 148.5mm;

            margin: 0;
            background-size: cover;
            background-repeat: no-repeat;
        }


        .p-v .p-v-i {
            border-right: 1px solid #000000;
            padding-right: 5px;
        }

        .p-v .p-v-i:last-child {
            border: 0 none;
            padding-right: 0;
            padding-left: 5px;
        }
    </style>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/css/bootstrap.min.css"
          rel="stylesheet"
          crossorigin="anonymous">
    <link href="/css/simple-grid.css" rel="stylesheet">
    <link rel="stylesheet" href="https://pro.fontawesome.com/releases/v5.15.1/css/all.css"
          integrity="sha384-9ZfPnbegQSumzaE7mks2IYgHoayLtuto3AS6ieArECeaR8nCfliJVuLh/GaQ1gyM"
          crossorigin="anonymous">
    <script src="https://kit.fontawesome.com/d9b4f2a6fa.js" crossorigin="anonymous"></script>
    <title>Orders</title>
</head>
<body>
<div class="order p-2">
    <div class="container">
        <div class="row" style="padding: 10px">
            <div class="col-12 text-center">
                <h5>${invoice.getInvoiceType().name()}</h5>
                <h2 class="text-center">${tenant.getName()}</h2>
                <p>${tenant.getAddress()}</p>
                <p><i class="fas fa-phone"></i> ${tenant.getMobile()}</p>
                <hr>
            </div>
        </div>
        <div class="row" style="border-bottom: 2px solid #aaaaaa;padding: 10px">
            <div class="col-4">
                <div class="d-flex flex-column justify-content-center">
                    <div class="font-heavy">
                        ${invoice.getInvoiceType().name()} No : ${invoice.getSInvoiceNo()} <br/>
                        Date :
                        ${invoice.getInvoiceDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))}
                    </div>
                </div>
            </div>
            <div class="col-8">
                <div class="d-flex justify-content-end align-content-end align-items-end text-end font-italic h-100">
                    ${invoice.getCustomer().getName()} <br/>
                    ${invoice.getCustomer().getAddress()}
                </div>

            </div>

        </div>
        @for(var li : invoice.getLineItems())
            <div class="row font-heavy py-2" style="border-bottom: 1px solid #aaaaaa;font-size: 12pt;">
                <div class="col-6">Product</div>
                <div class="col-1 text-end">Qty</div>
                <div class="col-3 text-center">Price</div>
                <div class="col-2 text-end">Net</div>
            </div>
            <div class="row mb-2 py-2" style="font-size: 12pt">
                <div class="col-6 text-capitalize">
                    ${li.product().getName()} &ndash; ${li.getVariant()}
                </div>
                <div class="col-1 text-end">${li.getQty()}</div>
                <div class="col-3 text-center">
                    &#8377; ${li.getPrice()}
                </div>
                <div class="col-2 h-100">
                    <div class="d-flex h-100 text-end align-content-end align-items-end justify-content-end">
                        &#8377; ${li.getAmount()}
                    </div>
                </div>
            </div>
        @endfor


        @if(invoice.getDiscount() > 0.0)
            <div class="row font-heavy mb-2 py-2" style="border-top: 1px solid #aaaaaa;font-size: 12pt">
                <div class="col-6">Discount</div>
                <div class="col-2">&nbsp;</div>
                <div class="col-2">&nbsp;</div>
                <div class="col-2 text-end">- &#8377; ${invoice.getDiscount()}</div>
            </div>
        @endif

        <div class="row font-heavy mb-3 py-4"
             style="border-top: 1px solid #aaaaaa;border-bottom: 2px solid #aaaaaa;font-size: 12pt">
            <div class="col-6">Total</div>
            <div class="col-2">&nbsp;</div>
            <div class="col-2">&nbsp;</div>
            <div class="col-2 text-end">&#8377; ${invoice.getInvoiceAmt()}</div>
        </div>
        
        @if(invoice.getInvoiceType() == InvoiceType.QUOTATION)
            <p class="w-100 text-center border-1" style="border: 1px solid #888; font-size: small">
                Prices are Subject to Change <br />
                Prices are Exclusive of Taxes
            </p>
        @endif

        <div class="mt-5 d-flex text-end flex-column">
            <h4>For ${tenant.getName()}</h4>
            <br />
            <br />
            <h6>Authorized Signatory</h6>
        </div>


    </div>
</div>
</body>
</html>
