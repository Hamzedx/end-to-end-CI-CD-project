async function validateCompany(r) {
    try {
        // 1. بياخد الـ JSON اللي إنت باعته ويطلع منه رقم الشركة
        let body = JSON.parse(r.requestText);
        let companyId = body.companyId;

        if (!companyId) {
            r.return(400, JSON.stringify({ error: "companyId is required" }));
            return;
        }

        // 2. بيبعت طلب داخلي في الخلفية لـ company-service يسألها الشركة موجودة ولا لأ
        let res = await r.subrequest('/_internal_company_check/' + companyId);

        if (res.status === 200) {
            // 3. الشركة موجودة -> يمرر طلبك الأصلي لـ job-service
            r.internalRedirect('@job_service_backend');
        } else {
            // الشركة مش موجودة -> يوقف الطلب ويرجعلك Error 400
            r.return(400, JSON.stringify({ error: "Company not found with id: " + companyId }));
        }
    } catch (e) {
        r.return(400, JSON.stringify({ error: "Invalid JSON payload" }));
    }
}

export default { validateCompany };
